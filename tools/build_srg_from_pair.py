#!/usr/bin/env python3
"""Build an MCP->SRG mapping file from a pair of jars compiled from the SAME
source: one with MCP (deobfuscated) member names, one with SRG member names.

ForgeGradle reobfuscation only renames members (fields, methods, and the
class/member references inside the constant pool).  It does not add, remove or
reorder entries.  So for each class present in both jars we can pair:

  * declared fields/methods  by (table index, descriptor)
  * Fieldref / Methodref / InterfaceMethodref constant-pool entries by index

and emit SRG lines for every renamed member:

    FD: <mcpClass>/<mcpName> <srgClass>/<srgName>
    MD: <mcpClass>/<mcpName> (<mcpDesc>) <srgClass>/<srgName> (<srgDesc>)

Class names are identical in MCP and SRG for 1.7.10 Forge, so no CL lines.
This captures references to Minecraft members (e.g. Material.rock) that the mod
uses but does not declare.

Usage:
    build_srg_from_pair.py <mcp.jar> <srg.jar> <out.srg>
"""
import struct
import sys
import zipfile

TAG_UTF8 = 1
TAG_INTEGER = 3
TAG_FLOAT = 4
TAG_LONG = 5
TAG_DOUBLE = 6
TAG_CLASS = 7
TAG_STRING = 8
TAG_FIELDREF = 9
TAG_METHODREF = 10
TAG_INTERFACE_METHODREF = 11
TAG_NAME_AND_TYPE = 12
TAG_METHOD_HANDLE = 15
TAG_METHOD_TYPE = 16
TAG_INVOKE_DYNAMIC = 18

TAG_SIZES = {
    TAG_INTEGER: 4, TAG_FLOAT: 4, TAG_LONG: 8, TAG_DOUBLE: 8,
    TAG_CLASS: 2, TAG_STRING: 2, TAG_FIELDREF: 4, TAG_METHODREF: 4,
    TAG_INTERFACE_METHODREF: 4, TAG_NAME_AND_TYPE: 4, TAG_METHOD_HANDLE: 3,
    TAG_METHOD_TYPE: 2, TAG_INVOKE_DYNAMIC: 4,
}


def parse_cp(data):
    """Parse a class file's constant pool.

    Returns (this_name, fields, methods, refs) where:
      fields/methods = list of (name, descriptor) in declaration order
      refs = list of (kind, class_name, name, descriptor) for Fieldref(9),
             Methodref(10), InterfaceMethodref(11) entries, in cp order.
    """
    if len(data) < 10 or data[:4] != b'\xca\xfe\xba\xbe':
        return None
    pos = 8
    cp_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2
    utf8 = [None] * cp_count
    class_names = {}     # cp index -> class name
    nat = {}             # cp index -> (name, desc)
    raw_refs = []        # (tag, class_idx, nameandtype_idx)
    i = 1
    while i < cp_count:
        tag = data[pos]
        pos += 1
        if tag == TAG_UTF8:
            ln = struct.unpack('>H', data[pos:pos + 2])[0]
            pos += 2
            utf8[i] = data[pos:pos + ln].decode('utf-8', errors='surrogateescape')
            pos += ln
        elif tag == TAG_CLASS:
            t = struct.unpack('>H', data[pos:pos + 2])[0]
            pos += 2
            class_names[i] = t  # raw utf8 index; resolved after the walk
        elif tag == TAG_NAME_AND_TYPE:
            ni, di = struct.unpack('>HH', data[pos:pos + 4])
            pos += 4
            nat[i] = (ni, di)  # raw utf8 indices; resolved after the walk
        elif tag in (TAG_FIELDREF, TAG_METHODREF, TAG_INTERFACE_METHODREF):
            ci, nti = struct.unpack('>HH', data[pos:pos + 4])
            pos += 4
            raw_refs.append((i, tag, ci, nti))
        else:
            size = TAG_SIZES.get(tag)
            if size is None:
                raise ValueError('unknown cp tag %d at %d' % (tag, i))
            pos += size
            if tag in (TAG_LONG, TAG_DOUBLE):
                i += 1
        i += 1

    # resolve CLASS entries to their utf8 names now that all UTF8s are known
    class_names = {idx: utf8[t] for idx, t in class_names.items() if utf8[t] is not None}
    nat = {idx: (utf8[ni], utf8[di]) for idx, (ni, di) in nat.items()
           if utf8[ni] is not None and utf8[di] is not None}

    # resolve refs now that all CLASS / NameAndType entries are known
    refs = []
    for cidx, tag, ci, nti in raw_refs:
        cname = class_names.get(ci)
        nname, ndesc = nat.get(nti, (None, None))
        refs.append((tag, cidx, cname, nname, ndesc))

    access_flags, this_class, super_class = struct.unpack('>HHH', data[pos:pos + 6])
    pos += 6
    iface_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2 + 2 * iface_count
    this_name = class_names.get(this_class)

    def members(p):
        count = struct.unpack('>H', data[p:p + 2])[0]
        p += 2
        out = []
        for _ in range(count):
            acc, nidx, didx = struct.unpack('>HHH', data[p:p + 6])
            p += 6
            attr_start = p
            ac = struct.unpack('>H', data[p:p + 2])[0]
            p += 2
            for _ in range(ac):
                p += 2
                aln = struct.unpack('>I', data[p:p + 4])[0]
                p += 4 + aln
            out.append((utf8[nidx], utf8[didx], data[attr_start:p]))
        return p, out

    pos, fields = members(pos)
    pos, methods = members(pos)
    return this_name, fields, methods, refs


def main():
    mcp_jar, srg_jar, out = sys.argv[1], sys.argv[2], sys.argv[3]
    zm = zipfile.ZipFile(mcp_jar)
    zs = zipfile.ZipFile(srg_jar)
    common = sorted(n for n in set(zm.namelist()) & set(zs.namelist())
                    if n.endswith('.class'))

    fd = {}
    md = {}
    n_field_refs = n_method_refs = 0
    skipped = 0
    for name in common:
        rm = parse_cp(zm.read(name))
        rs = parse_cp(zs.read(name))
        if rm is None or rs is None:
            continue
        this_m, fields_m, methods_m, refs_m = rm
        this_s, fields_s, methods_s, refs_s = rs
        if this_m is None or this_s is None:
            continue

        # declared members: the mod's own members keep MCP names in both jars,
        # so only record a mapping when the name actually differs.
        for (nm, desc, _), (sn, sdesc, _) in zip(fields_m, fields_s):
            if desc == sdesc and nm != sn:
                fd[(this_m, nm)] = (this_s, sn)
            elif desc != sdesc:
                skipped += 1
        for (nm, desc, _), (sn, sdesc, _) in zip(methods_m, methods_s):
            if desc == sdesc and nm != sn:
                md[(this_m, nm, desc)] = (this_s, sn, sdesc)
            elif desc != sdesc:
                skipped += 1

        # pair constant-pool refs: group by (tag, class, desc), sort by cp
        # index, and pair MCP vs SRG positionally (compiler emits refs in the
        # same source order in both jars).
        from collections import defaultdict

        def group(refs):
            g = defaultdict(list)
            for (tag, cidx, c, n, d) in refs:
                if c is None or n is None:
                    continue
                g[(tag, c, d)].append((cidx, n))
            for k in g:
                g[k].sort(key=lambda x: x[0])
            return g

        gm = group(refs_m)
        gs = group(refs_s)
        for key in gm:
            if key not in gs:
                skipped += 1
                continue
            lm = gm[key]
            ls = gs[key]
            tag, c, d = key
            n_pair = min(len(lm), len(ls))
            for idx in range(n_pair):
                nm, sn = lm[idx][1], ls[idx][1]
                if nm == sn:
                    continue
                if tag == TAG_FIELDREF:
                    fd[(c, nm)] = (c, sn)
                    n_field_refs += 1
                else:
                    md[(c, nm, d)] = (c, sn, d)
                    n_method_refs += 1

    with open(out, 'w', encoding='utf-8') as f:
        for (c, n), (sc, sn) in sorted(fd.items()):
            f.write('FD: %s/%s %s/%s\n' % (c, n, sc, sn))
        for (c, n, d), (sc, sn, sd) in sorted(md.items()):
            f.write('MD: %s/%s (%s) %s/%s (%s)\n' % (c, n, d, sc, sn, sd))
    print('classes: %d  fields(decl+ref): %d  methods(decl+ref): %d  '
          'field_refs: %d  method_refs: %d  skipped: %d'
          % (len(common), len(fd), len(md), n_field_refs, n_method_refs, skipped))
    print('wrote', out)


if __name__ == '__main__':
    main()
