#!/usr/bin/env python3
"""Merge a class-qualified MCP->SRG diff mapping with the flat MCP->SRG CSV
mappings (fields.csv / methods.csv) to cover Minecraft members the diff did not
reference.

A member referenced by the target jar but absent from the diff map is a "gap".
For each gap we look up the flat CSV map.  Members that ForgeGradle deliberately
keeps as MCP names (they appear as MCP-named refs to net/minecraft/* in the
known-good SRG jar) are added to an exclusion set and left untouched.

Output is a class-qualified FD/MD SRG file suitable for reobfuscate.py.

Usage:
    merge_csv_mapping.py <diff.srg> <target.jar> <good_srg.jar> \
        <fields.csv> <methods.csv> <out.srg>
"""
import csv
import re
import sys
import zipfile

sys.path.insert(0, __import__('os').path.dirname(__file__))
from build_srg_from_pair import parse_cp

SRG_RE = re.compile(r'^(field|func)_\d+_[A-Za-z0-9_]+$')


def load_csv(path, is_method):
    out = {}
    with open(path, 'r', encoding='utf-8', errors='replace', newline='') as f:
        r = csv.reader(f)
        header = next(r, None)
        for row in r:
            if len(row) < 2:
                continue
            srg, name = row[0].strip(), row[1].strip()
            if not srg or not name:
                continue
            out[name] = srg
    return out


def parse_diff(path):
    fd = {}
    md = {}
    with open(path, 'r', encoding='utf-8', errors='replace') as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            parts = line.split(None, 2)
            if len(parts) < 2:
                continue
            kind = parts[0].rstrip(':')
            if kind == 'FD' and len(parts) == 3:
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
                if not (ldesc_tok.startswith('(') and ldesc_tok.endswith(')')):
                    continue
                ldesc = ldesc_tok[1:-1]
                if not (rdesc_tok.startswith('(') and rdesc_tok.endswith(')')):
                    continue
                rdesc = rdesc_tok[1:-1]
                lclass, lname = lhead.rsplit('/', 1)
                rclass, rname = rhead.rsplit('/', 1)
                md[(lclass, lname, ldesc)] = (rclass, rname)
    return fd, md


def excluded_mcp_refs(jar_path):
    """Set of (class, name) that are MCP-named refs to net/minecraft/* in the
    known-good SRG jar -- i.e. members ForgeGradle keeps as MCP."""
    z = zipfile.ZipFile(jar_path)
    ex = set()
    for n in z.namelist():
        if not n.endswith('.class'):
            continue
        r = parse_cp(z.read(n))
        if r is None:
            continue
        for (tag, cidx, c, nm, d) in r[3]:
            if c and c.startswith('net/minecraft/') and nm:
                if not (nm == '<init>' or nm == '<clinit>' or SRG_RE.match(nm)):
                    ex.add((c, nm))
    return ex


def main():
    diff_srg, target_jar, good_jar, fields_csv, methods_csv, out = sys.argv[1:7]
    fd, md = parse_diff(diff_srg)
    flat_fd = load_csv(fields_csv, False)
    flat_md = load_csv(methods_csv, True)
    excluded = excluded_mcp_refs(good_jar)

    # collect target MC refs not covered by the diff
    z = zipfile.ZipFile(target_jar)
    gaps_fd = {}
    gaps_md = {}
    for n in z.namelist():
        if not n.endswith('.class'):
            continue
        r = parse_cp(z.read(n))
        if r is None:
            continue
        for (tag, cidx, c, nm, d) in r[3]:
            if not (c and c.startswith('net/minecraft/') and nm):
                continue
            if (c, nm) in fd:
                continue
            if (c, nm, d) in md:
                continue
            if (c, nm) in excluded:
                continue  # ForgeGradle keeps this MCP; do not touch
            if tag == 9:  # FIELDREF
                if nm in flat_fd and flat_fd[nm] != nm:
                    gaps_fd[(c, nm)] = (c, flat_fd[nm])
            else:
                if nm in flat_md and flat_md[nm] != nm:
                    gaps_md[(c, nm, d)] = (c, flat_md[nm])

    with open(out, 'w', encoding='utf-8') as f:
        for key in sorted(set(fd) | set(gaps_fd)):
            sc, sn = fd.get(key) or gaps_fd[key]
            f.write('FD: %s/%s %s/%s\n' % (key[0], key[1], sc, sn))
        for key in sorted(set(md) | set(gaps_md)):
            sc, sn = md.get(key) or gaps_md[key]
            f.write('MD: %s/%s (%s) %s/%s (%s)\n'
                    % (key[0], key[1], key[2], sc, sn, key[2]))
    print('diff FD: %d  MD: %d  |  gap FD: %d  MD: %d  |  excluded: %d'
          % (len(fd), len(md), len(gaps_fd), len(gaps_md), len(excluded)))
    print('wrote', out)


if __name__ == '__main__':
    main()
