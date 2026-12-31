#!/usr/bin/env python3
"""Deobfuscate the Minecraft 1.7.10 jar using MCP SRG mappings (notch -> mcp).

Reads an obfuscated MC jar and a notch-mcp.srg mapping file, renames every
class, field and method (and class references inside descriptors) to their MCP
names, and writes a new jar. Used to produce lib/minecraft-1.7.10-deobf.jar,
the compile-time API classpath for building the mod without ForgeGradle.

Class files are parsed and rebuilt at the byte level:
- the constant pool is re-serialized with renamed UTF8 entries (class names in
  descriptors / CLASS entries are renamed in place);
- per-class field and method tables are re-serialized with renamed member
  names. Each renamed member gets a FRESH UTF8 entry appended to the pool, so
  fields and methods that share the same obfuscated letter (e.g. field `a` and
  method `a`) never collide;
- NameAndType entries that reference this class's own renamed members are
  redirected to the fresh entries, keeping self-references intact.
"""
import re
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


def parse_mappings(path):
    cl = {}       # notch class name -> mcp class name
    fd = {}       # (notch class, notch field) -> (mcp class, mcp field)
    md = {}       # (notch class, notch method, notch desc) -> (mcp class, mcp method, mcp desc)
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
                a, b = parts[1].split('/', 1)
                c, d = parts[2].rsplit('/', 1)
                fd[(a, b)] = (c, d)
            elif kind == 'MD':
                # Format: "MD: cls/mth (desc) mcpcls/mcpmth (mcpdesc)".
                # The left side spans up to the right side, which always starts
                # with "net/" (fully-qualified MCP class). The letter and '('
                # may be separated by a space, and the descriptor itself may
                # contain ')' (arrays), so locate the first '(' on each side.
                rest = line.split(None, 1)[1]
                try:
                    sep = rest.index(' net/')
                except ValueError:
                    continue
                left, right = rest[:sep], rest[sep + 1:]
                if '(' not in left or '(' not in right:
                    continue
                lp = left.index('(')
                rp = right.index('(')
                lclass = left.split('/', 1)[0]
                lname = left[left.index('/') + 1:lp].strip()
                ldesc = left[lp:]
                rhead = right[:rp]
                rclass, rname = rhead.rsplit('/', 1)
                rname = rname.strip()
                rdesc = right[rp:]
                md[(lclass, lname, ldesc)] = (rclass, rname, rdesc)
    return cl, fd, md


def build_class_regex(cl):
    # Replace class references inside descriptors: L<name>; and [<name>
    # Sort keys by length descending so longer names win.
    keys = sorted(cl.keys(), key=len, reverse=True)
    pattern = re.compile(
        r'(L(' + '|'.join(re.escape(k) for k in keys) + r');)'
    )
    arr_pattern = re.compile(
        r'(\[(' + '|'.join(re.escape(k) for k in keys) + r'))'
    )
    return pattern, arr_pattern


def rename_utf8(text, cl, cl_re, arr_re, cl_exact):
    def sub(m):
        return 'L' + cl[m.group(2)] + ';'

    def sub_arr(m):
        return '[' + cl[m.group(2)]

    text = cl_re.sub(sub, text)
    text = arr_re.sub(sub_arr, text)
    if text in cl_exact:
        text = cl_exact[text]
    return text


def process_class(data, cl, fd, md, cl_re, arr_re, cl_exact):
    if len(data) < 10 or data[:4] != b'\xca\xfe\xba\xbe':
        return None
    pos = 8
    cp_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2

    utf8 = [None] * cp_count
    i = 1
    while i < cp_count:
        tag = data[pos]
        pos += 1
        if tag == TAG_UTF8:
            ln = struct.unpack('>H', data[pos:pos + 2])[0]
            pos += 2
            utf8[i] = data[pos:pos + ln].decode('utf-8', errors='surrogateescape')
            pos += ln
        elif tag in TAG_SIZES:
            size = TAG_SIZES[tag]
            pos += size
            if tag in (TAG_LONG, TAG_DOUBLE):
                i += 1  # takes two slots
        else:
            raise ValueError('unknown cp tag %d at index %d' % (tag, i))
        i += 1

    access_flags, this_class, super_class = struct.unpack('>HHH', data[pos:pos + 6])
    pos += 6
    iface_count = struct.unpack('>H', data[pos:pos + 2])[0]
    pos += 2
    iface_entries = struct.unpack('>' + 'H' * iface_count, data[pos:pos + 2 * iface_count])
    pos += 2 * iface_count

    def get_class_entry_name(cp_idx):
        # this_class is a cp index of a CLASS entry; walk the pool to find the
        # UTF8 index it points to.
        p = 10
        i = 1
        while i < cp_count:
            tag = data[p]
            p += 1
            if tag == TAG_UTF8:
                ln = struct.unpack('>H', data[p:p + 2])[0]
                p += 2 + ln
            elif tag in TAG_SIZES:
                if tag == TAG_CLASS and i == cp_idx:
                    target = struct.unpack('>H', data[p:p + 2])[0]
                    return utf8[target]
                p += TAG_SIZES[tag]
                if tag in (TAG_LONG, TAG_DOUBLE):
                    i += 1
            else:
                raise ValueError('bad tag %d' % tag)
            i += 1
        return None

    this_name = get_class_entry_name(this_class)

    def parse_members(p):
        count = struct.unpack('>H', data[p:p + 2])[0]
        p += 2
        members = []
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
            members.append((acc, nidx, didx, data[attr_start:p]))
        return p, members

    pos, fields = parse_members(pos)
    pos, methods = parse_members(pos)
    end_pos = pos  # class file ends after the method table

    used_name_idx = set()
    for _, nidx, _, _ in fields:
        used_name_idx.add(nidx)
    for _, nidx, _, _ in methods:
        used_name_idx.add(nidx)

    # Renames per member ENTRY (not per shared UTF8 index): a field and a
    # method may share the same obfuscated letter (and the same UTF8 index),
    # so each renamed member gets its own fresh UTF8 entry.
    field_new = [None] * len(fields)
    method_new = [None] * len(methods)
    appended_text = {}     # new utf8 index -> text
    next_idx = cp_count
    for k, (_, nidx, _, _) in enumerate(fields):
        name = utf8[nidx]
        key = (this_name, name)
        if key in fd:
            field_new[k] = next_idx
            appended_text[next_idx] = fd[key][1]
            next_idx += 1
    for k, (_, nidx, didx, _) in enumerate(methods):
        name = utf8[nidx]
        desc = utf8[didx]
        key = (this_name, name, desc)
        if key in md:
            method_new[k] = next_idx
            appended_text[next_idx] = md[key][1]
            next_idx += 1

    # Fresh UTF8 entries for class-name collisions: a UTF8 entry used as a
    # member name whose text is also a notch class name referenced elsewhere
    # in this class cannot be renamed in place, so class refs to it are
    # redirected to a fresh entry with the MCP class name.
    idx_redirect = {}      # old utf8 index -> new utf8 index (class-name refs)
    for i in range(1, cp_count):
        if i in used_name_idx and utf8[i] in cl:
            idx_redirect[i] = next_idx
            appended_text[next_idx] = cl[utf8[i]]
            next_idx += 1

    # Map old member-name index -> a fresh index (first renamed member wins;
    # only used for NameAndType self-references, which cannot carry the
    # descriptor and are therefore best-effort).
    rename_map = {}
    for k, (_, nidx, _, _) in enumerate(fields):
        if field_new[k] is not None:
            rename_map[nidx] = field_new[k]
    for k, (_, nidx, _, _) in enumerate(methods):
        if method_new[k] is not None:
            rename_map.setdefault(nidx, method_new[k])

    # In-place renames for UTF8 entries that are NOT member names: class
    # references inside descriptors, CLASS entries' targets, etc.
    in_place = {}
    for i in range(1, cp_count):
        if utf8[i] is None or i in used_name_idx:
            continue
        in_place[i] = rename_utf8(utf8[i], cl, cl_re, arr_re, cl_exact)

    # NameAndType entries whose class target is THIS class and whose name is a
    # renamed member: redirect the name part to the fresh UTF8 entry so
    # self-references (Methodref/Fieldref to own members) stay valid.
    nat_redirect = {}      # nameandtype cp index -> new name utf8 idx
    p = 10
    i = 1
    nat_idx_of = {}       # cp index -> (class_utf8_target_idx, name_utf8_idx)
    while i < cp_count:
        tag = data[p]
        p += 1
        if tag == TAG_UTF8:
            ln = struct.unpack('>H', data[p:p + 2])[0]
            p += 2 + ln
        elif tag in TAG_SIZES:
            if tag == TAG_NAME_AND_TYPE:
                cls_idx, name_idx2 = struct.unpack('>HH', data[p:p + 4])
                # resolve the CLASS entry's target utf8 index
                t = None
                q = 10
                j = 1
                while j < cp_count:
                    tg = data[q]
                    q += 1
                    if tg == TAG_UTF8:
                        ln2 = struct.unpack('>H', data[q:q + 2])[0]
                        q += 2 + ln2
                    elif tg in TAG_SIZES:
                        if tg == TAG_CLASS and j == cls_idx:
                            t = struct.unpack('>H', data[q:q + 2])[0]
                            break
                        q += TAG_SIZES[tg]
                        if tg in (TAG_LONG, TAG_DOUBLE):
                            j += 1
                    else:
                        raise ValueError('bad tag %d' % tg)
                    j += 1
                if t is not None and utf8[t] == this_name and name_idx2 in rename_map:
                    nat_redirect[i] = appended[name_idx2]
                nat_idx_of[i] = (cls_idx, name_idx2)
            p += TAG_SIZES[tag]
            if tag in (TAG_LONG, TAG_DOUBLE):
                i += 1
        else:
            raise ValueError('unknown cp tag %d' % tag)
        i += 1

    # Serialize
    out = bytearray()
    out += data[:8]
    out += struct.pack('>H', next_idx)
    i = 1
    pos = 8 + 2
    while i < cp_count:
        tag = data[pos]
        out.append(tag)
        pos += 1
        if tag == TAG_UTF8:
            ln = struct.unpack('>H', data[pos:pos + 2])[0]
            pos += 2
            text = in_place.get(i, utf8[i])
            encoded = text.encode('utf-8', errors='surrogateescape')
            out += struct.pack('>H', len(encoded))
            out += encoded
            pos += ln
        elif tag in TAG_SIZES:
            size = TAG_SIZES[tag]
            if tag == TAG_CLASS:
                target = struct.unpack('>H', data[pos:pos + size])[0]
                if target in idx_redirect:
                    target = idx_redirect[target]
                out += struct.pack('>H', target)
            elif tag == TAG_NAME_AND_TYPE:
                cls_idx, name_idx2 = struct.unpack('>HH', data[pos:pos + size])
                if cls_idx in idx_redirect:
                    cls_idx = idx_redirect[cls_idx]
                if i in nat_redirect:
                    name_idx2 = nat_redirect[i]
                out += struct.pack('>HH', cls_idx, name_idx2)
            else:
                out += data[pos:pos + size]
            pos += size
            if tag in (TAG_LONG, TAG_DOUBLE):
                i += 1
        else:
            raise ValueError('unknown cp tag %d' % tag)
        i += 1
    for new_idx in sorted(appended_text):
        out.append(TAG_UTF8)
        encoded = appended_text[new_idx].encode('utf-8')
        out += struct.pack('>H', len(encoded))
        out += encoded

    # Header
    out += struct.pack('>HHH', access_flags, this_class, super_class)
    out += struct.pack('>H', len(iface_entries))
    out += struct.pack('>' + 'H' * len(iface_entries), *iface_entries)

    # Fields and methods: re-serialize with renamed member names.
    # Visibility is forced to public: the historical MCP deobfuscated
    # compile environment (ForgeGradle 1.2 classpath) exposed MC members so
    # mods could access package-private/private client fields (RenderBlocks
    # render bounds, FontRenderer pos, ...). This jar is a compile-time
    # classpath only, so opening visibility replicates that environment.
    out += struct.pack('>H', len(fields))
    for k, (acc, nidx, didx, attrs) in enumerate(fields):
        out += struct.pack('>HHH', (acc & ~0x6) | 0x1, field_new[k] if field_new[k] is not None else nidx, didx)
        out += attrs
    out += struct.pack('>H', len(methods))
    for k, (acc, nidx, didx, attrs) in enumerate(methods):
        out += struct.pack('>HHH', (acc & ~0x6) | 0x1, method_new[k] if method_new[k] is not None else nidx, didx)
        out += attrs

    # Anything after the method table (should be nothing) is preserved.
    out += data[end_pos:]
    return bytes(out)


def main():
    if len(sys.argv) != 4:
        sys.exit('usage: deobfuscate.py <in.jar> <notch-mcp.srg> <out.jar>')
    in_jar, mapping, out_jar = sys.argv[1], sys.argv[2], sys.argv[3]
    cl, fd, md = parse_mappings(mapping)
    cl_re, arr_re = build_class_regex(cl)
    cl_exact = cl

    with zipfile.ZipFile(in_jar) as zin, zipfile.ZipFile(out_jar, 'w', zipfile.ZIP_DEFLATED) as zout:
        total = 0
        renamed = 0
        for item in zin.infolist():
            data = zin.read(item.filename)
            name = item.filename
            if item.filename.endswith('.class'):
                total += 1
                # Rename the entry file name itself via the class mapping so
                # javac can find classes by their MCP names
                stem = item.filename[:-len('.class')]
                if stem in cl:
                    name = cl[stem] + '.class'
                new_data = process_class(data, cl, fd, md, cl_re, arr_re, cl_exact)
                if new_data is not None and new_data != data:
                    renamed += 1
                    zout.writestr(name, new_data)
                else:
                    zout.writestr(name, data)
            else:
                zout.writestr(item, data)
        print('classes: %d, renamed: %d' % (total, renamed))


if __name__ == '__main__':
    main()
