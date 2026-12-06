#!/usr/bin/env python3
"""Fit BluSunrize's upstream gun turret inventory geometry into the one-block prototype."""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/gun_turret'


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
            vertices.append('v %.6f %.6f %.6f' % (.27+x*.48, y*.48, .44+z*.48))
        elif parts[0] == 'vt':
            texture.append(line)
        elif parts[0] == 'f':
            if len(parts) != 5 or any(len(p.split('/')) != 2 for p in parts[1:]):
                raise ValueError('Expected textured quads')
            faces.append(line)
    if not vertices or not texture or not faces:
        raise ValueError('Missing geometry')
    return '\n'.join(['# Geometry by BluSunrize, scaled for the 1.7.10 prototype.'] + vertices + texture + ['o turret'] + faces) + '\n'


if __name__ == '__main__':
    (DIRECTORY / 'gun_turret_prototype.obj').write_text(convert((DIRECTORY / 'gun_turret_upstream.obj').read_text()), encoding='utf-8')
