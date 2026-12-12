#!/usr/bin/env python3
"""Adapt Damien A.W. Hazard's upstream Tesla coil model for Forge 1.7.10.

The original points along negative Z and is nearly two blocks long. Both variants
are rotated upright. Only the existing one-block prototype is scaled down; the
full-size variant is prepared for a future two-block implementation.
"""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/tesla_coil'


def convert(text, full_size=False):
    vertices, texture, faces = [], [], []
    for line in text.splitlines():
        parts = line.split()
        if not parts:
            continue
        if parts[0] == 'v':
            if len(parts) != 4:
                raise ValueError('Unexpected vertex')
            x, y, z = map(float, parts[1:])
            vertices.append('v %.6f %.6f %.6f' % ((x, 1-z, y) if full_size else (.25+x*.5, (1-z)*.5, .25+y*.5)))
        elif parts[0] == 'vt':
            texture.append(line)
        elif parts[0] == 'f':
            if len(parts) != 5 or any(len(p.split('/')) != 2 for p in parts[1:]):
                raise ValueError('Expected textured quads')
            faces.append(line)
    if not vertices or not texture or not faces:
        raise ValueError('Missing geometry')
    comment = '# Geometry by Damien A.W. Hazard, original scale for a future two-block coil.' if full_size else '# Geometry by Damien A.W. Hazard, adapted for the 1.7.10 prototype.'
    return '\n'.join([comment] + vertices + texture + ['o coil'] + faces) + '\n'


if __name__ == '__main__':
    source = (DIRECTORY / 'teslacoil_upstream.obj').read_text()
    (DIRECTORY / 'teslacoil_prototype.obj').write_text(convert(source), encoding='utf-8')
    (DIRECTORY / 'teslacoil_fullsize.obj').write_text(convert(source, full_size=True), encoding='utf-8')
