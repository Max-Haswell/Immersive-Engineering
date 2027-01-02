#!/usr/bin/env python3
"""Reobfuscate an MCP-named jar to SRG names using an MCP->SRG mapping file.

Given a jar compiled against deobfuscated (MCP) Minecraft classes and an SRG
mapping file (FD/MD lines mapping MCP member names to SRG member names), this
renames:

  * declared field/method names of each class  (FD/MD)
  * Fieldref / Methodref / InterfaceMethodref member names referenced in the
    constant pool (the names a mod uses from Minecraft classes, e.g.
    Material.rock -> Material.field_151576_e)
  * class references inside descriptors and CLASS entries  (CL, if any)

Class names are identical between MCP and SRG for 1.7.10 Forge, so CL is usually
empty.  Member renames use FRESH UTF8 entries so a field and a method that
share an obfuscated letter never collide.

Usage:
    reobfuscate.py <in.jar> <mcp-srg.srg> <out.jar>
"""
import struct
import sys
import zipfile
from collections import defaultdict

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


def parse_mappings(path):
    cl = {}
    fd = {}      # (class, name) -> (srgClass, srgName)
    md = {}      # (class, name, desc) -> (srgClass, srgName, srgDesc)
    with open(path, 'r', encoding='utf-8', errors='replace') as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            parts = line.split(None, 2)
            if len(parts) < 2:
                continue
            kind = parts[0].rstrip(':')
            if kind == 'CL' and len(parts) == 3:
                cl[parts[1]] = parts[2]
            elif kind == 'FD' and len(parts) == 3:
                a, b = parts[1].rsplit('/', 1)
                c, d = parts[2].rsplit('/', 1)
                fd[(a, b)] = (c, d)
            elif kind == 'MD':
                # Format: "MD: cls/name (desc) cls/name (desc)".  JVM
                # descriptors never contain spaces, so splitting the payload
                # on whitespace yields exactly four tokens:
                #   [left_class/name, "(desc)", right_class/name, "(desc)"]
                # (the old " net/" split only matched refs to net/minecraft/*
                # and silently dropped every declared member of the mod, whose
                # both sides are blusunrize/...).
                rest = line.split(None, 1)[1]
                toks = rest.split()
                if len(toks) != 4:
                    continue
                lhead, ldesc_tok, rhead, rdesc_tok = toks
                # ldesc_tok is "(desc)" — strip the wrapping parens
                if not (ldesc_tok.startswith('(') and ldesc_tok.endswith(')')):
                    continue
                ldesc = ldesc_tok[1:-1]
                if not (rdesc_tok.startswith('(') and rdesc_tok.endswith(')')):
                    continue
                rdesc = rdesc_tok[1:-1]
                lclass, lname = lhead.rsplit('/', 1)
                rclass, rname = rhead.rsplit('/', 1)
                md[(lclass, lname, ldesc)] = (rclass, rname, rdesc)
    return cl, fd, md


def parse_class(data):
    """Parse a class file. Returns a dict with cp info and member tables."""
    if len(data) < 10 or data[:4] != b'\xca\xfe\xba\xbe':
        return None
    pos = 8
    cp_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2
    utf8 = [None] * cp_count
    class_names = {}     # cp idx -> raw utf8 idx
    nat = {}             # cp idx -> (name_utf8_idx, desc_utf8_idx)
    raw_refs = []        # (cp_idx, tag, class_idx, nat_idx)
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
            class_names[i] = t
        elif tag == TAG_NAME_AND_TYPE:
            ni, di = struct.unpack('>HH', data[pos:pos + 4])
            pos += 4
            nat[i] = (ni, di)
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

    # resolve after full walk
    class_names = {idx: utf8[t] for idx, t in class_names.items() if utf8[t] is not None}
    nat = {idx: (utf8[ni], utf8[di]) for idx, (ni, di) in nat.items()
           if utf8[ni] is not None and utf8[di] is not None}
    refs = []
    for cidx, tag, ci, nti in raw_refs:
        cname = class_names.get(ci)
        nname, ndesc = nat.get(nti, (None, None))
        refs.append((cidx, tag, cname, nname, ndesc, ci, nti))

    header_start = pos  # offset of access_flags
    access_flags, this_class, super_class = struct.unpack('>HHH', data[pos:pos + 6])
    pos += 6
    iface_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2 + 2 * iface_count
    fields_start = pos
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
            out.append((acc, nidx, didx, data[attr_start:p]))
        return p, out

    pos, fields = members(pos)
    pos, methods = members(pos)
    end_pos = pos
    return {
        'utf8': utf8, 'class_names': class_names, 'nat': nat, 'refs': refs,
        'this_name': this_name, 'access_flags': access_flags,
        'this_class': this_class, 'super_class': super_class,
        'iface_count': iface_count, 'fields': fields, 'methods': methods,
        'end_pos': end_pos, 'cp_count': cp_count,
        'header_start': header_start, 'fields_start': fields_start,
    }


def reobf_class(data, cl, fd, md):
    info = parse_class(data)
    if info is None:
        return None
    utf8 = info['utf8']
    cp_count = info['cp_count']
    this_name = info['this_name']
    refs = info['refs']

    # --- build rename tables ---
    # declared members: fresh utf8 entries
    field_new = [None] * len(info['fields'])
    method_new = [None] * len(info['methods'])
    appended = {}      # new idx -> text
    next_idx = cp_count

    for k, (acc, nidx, didx, attrs) in enumerate(info['fields']):
        nm = utf8[nidx]
        key = (this_name, nm)
        if key in fd:
            field_new[k] = next_idx
            appended[next_idx] = fd[key][1]
            next_idx += 1
    for k, (acc, nidx, didx, attrs) in enumerate(info['methods']):
        nm = utf8[nidx]
        desc = utf8[didx]
        key = (this_name, nm, desc)
        if key in md:
            method_new[k] = next_idx
            appended[next_idx] = md[key][1]
            next_idx += 1

    # ref member renames: map old NameAndType cp idx -> fresh name utf8 idx
    nat_redirect = {}   # nat cp idx -> new name utf8 idx
    for (cidx, tag, cname, nname, ndesc, ci, nti) in refs:
        if nname is None:
            continue
        if tag == TAG_FIELDREF:
            key = (cname, nname)
            if key in fd and fd[key][1] != nname:
                if nti not in nat_redirect:
                    nat_redirect[nti] = next_idx
                    appended[next_idx] = fd[key][1]
                    next_idx += 1
        else:
            key = (cname, nname, ndesc)
            if key in md and md[key][1] != nname:
                if nti not in nat_redirect:
                    nat_redirect[nti] = next_idx
                    appended[next_idx] = md[key][1]
                    next_idx += 1

    # class-name redirects (for CL; identity for MCP->SRG but keep general)
    idx_redirect = {}
    used_name_idx = set()
    for _, nidx, _, _ in info['fields']:
        used_name_idx.add(nidx)
    for _, nidx, _, _ in info['methods']:
        used_name_idx.add(nidx)
    for i in range(1, cp_count):
        if i in used_name_idx and utf8[i] in cl:
            idx_redirect[i] = next_idx
            appended[next_idx] = cl[utf8[i]]
            next_idx += 1

    # in-place renames for class refs in descriptors (CL)
    in_place = {}
    for i in range(1, cp_count):
        if utf8[i] is None or i in used_name_idx:
            continue
        txt = utf8[i]
        # replace L<cls>; and [<cls> using cl
        new = txt
        for old, newc in cl.items():
            if 'L' + old + ';' in new:
                new = new.replace('L' + old + ';', 'L' + newc + ';')
            if '[' + old in new:
                new = new.replace('[' + old, '[' + newc)
        if new != txt:
            in_place[i] = new

    # --- serialize ---
    out = bytearray()
    out += data[:8]
    out += struct.pack('>H', next_idx)
    pos = 10
    i = 1
    while i < cp_count:
        tag = data[pos]
        out.append(tag)
        pos += 1
        if tag == TAG_UTF8:
            ln = struct.unpack('>H', data[pos:pos + 2])[0]
            pos += 2
            text = in_place.get(i, utf8[i])
            enc = text.encode('utf-8', errors='surrogateescape')
            out += struct.pack('>H', len(enc)) + enc
            pos += ln
        elif tag in TAG_SIZES:
            size = TAG_SIZES[tag]
            if tag == TAG_CLASS:
                t = struct.unpack('>H', data[pos:pos + 2])[0]
                if t in idx_redirect:
                    t = idx_redirect[t]
                out += struct.pack('>H', t)
            elif tag == TAG_NAME_AND_TYPE:
                ni, di = struct.unpack('>HH', data[pos:pos + 4])
                if i in nat_redirect:
                    ni = nat_redirect[i]
                out += struct.pack('>HH', ni, di)
            else:
                out += data[pos:pos + size]
            pos += size
            if tag in (TAG_LONG, TAG_DOUBLE):
                i += 1
        else:
            raise ValueError('unknown cp tag %d' % tag)
        i += 1
    for new_idx in sorted(appended):
        out.append(TAG_UTF8)
        enc = appended[new_idx].encode('utf-8')
        out += struct.pack('>H', len(enc)) + enc

    # Copy the header (access_flags, this/super, interfaces) verbatim: class
    # names are unchanged for MCP->SRG, so no rename is needed here.
    out += data[info['header_start']:info['fields_start']]

    out += struct.pack('>H', len(info['fields']))
    for k, (acc, nidx, didx, attrs) in enumerate(info['fields']):
        nn = field_new[k] if field_new[k] is not None else nidx
        out += struct.pack('>HHH', acc, nn, didx) + attrs
    out += struct.pack('>H', len(info['methods']))
    for k, (acc, nidx, didx, attrs) in enumerate(info['methods']):
        nn = method_new[k] if method_new[k] is not None else nidx
        out += struct.pack('>HHH', acc, nn, didx) + attrs
    out += data[info['end_pos']:]
    return bytes(out)


def main():
    if len(sys.argv) != 4:
        sys.exit('usage: reobfuscate.py <in.jar> <mcp-srg.srg> <out.jar>')
    in_jar, mapping, out_jar = sys.argv[1], sys.argv[2], sys.argv[3]
    cl, fd, md = parse_mappings(mapping)
    with zipfile.ZipFile(in_jar) as zin, \
            zipfile.ZipFile(out_jar, 'w', zipfile.ZIP_DEFLATED) as zout:
        total = renamed = 0
        for item in zin.infolist():
            data = zin.read(item.filename)
            name = item.filename
            if item.filename.endswith('.class'):
                total += 1
                stem = item.filename[:-len('.class')]
                if stem in cl:
                    name = cl[stem] + '.class'
                nd = reobf_class(data, cl, fd, md)
                if nd is not None and nd != data:
                    renamed += 1
                    zout.writestr(name, nd)
                else:
                    zout.writestr(name, data)
            else:
                zout.writestr(item, data)
        print('classes: %d, renamed: %d' % (total, renamed))


if __name__ == '__main__':
    main()
