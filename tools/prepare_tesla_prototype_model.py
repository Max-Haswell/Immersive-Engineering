#!/usr/bin/env python3
"""Adapt Damien A.W. Hazard's upstream Tesla coil model for the one-block prototype.

The original points along negative Z and is nearly two blocks long. Rotate it upright
and scale it uniformly by one half; preserve UVs and face indices for Forge 1.7.10.
"""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/tesla_coil'


def convert(text):
    vertices, texture, faces = [], [], []
    for line in text.splitlines():
        parts = line.split()
        if not parts:
            continue
        if parts[0] == 'v':
            if len(parts) != 4:
                raise ValueError('Unexpected vertex')
            x, y, z = map(float, parts[1:])
            vertices.append('v %.6f %.6f %.6f' % (.25 + x*.5, (1-z)*.5, .25 + y*.5))
        elif parts[0] == 'vt':
            texture.append(line)
        elif parts[0] == 'f':
            if len(parts) != 5 or any(len(p.split('/')) != 2 for p in parts[1:]):
                raise ValueError('Expected textured quads')
            faces.append(line)
    if not vertices or not texture or not faces:
        raise ValueError('Missing geometry')
    return '\n'.join(['# Geometry by Damien A.W. Hazard, adapted for the 1.7.10 prototype.'] + vertices + texture + ['o coil'] + faces) + '\n'


if __name__ == '__main__':
    (DIRECTORY / 'teslacoil_prototype.obj').write_text(convert((DIRECTORY / 'teslacoil_upstream.obj').read_text()), encoding='utf-8')
