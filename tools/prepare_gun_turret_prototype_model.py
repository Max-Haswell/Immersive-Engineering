#!/usr/bin/env python3
"""Convert BluSunrize's geometry for the legacy prototype or future full-size turret."""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/gun_turret'


def convert(text, full_size=False):
    vertices, texture, faces = [], [], {}
    group = None
    for line in text.splitlines():
        parts = line.split()
        if not parts:
            continue
        if parts[0] == 'v':
            if len(parts) != 4:
                raise ValueError('Unexpected vertex')
            x, y, z = map(float, parts[1:])
            vertices.append('v %.6f %.6f %.6f' % ((x,y,z) if full_size else (.27+x*.48, y*.48, .44+z*.48)))
        elif parts[0] == 'vt':
            texture.append(line)
        elif parts[0] == 'o':
            group = parts[1]
            if group not in ('base', 'gun', 'action') or group in faces:
                raise ValueError('Unexpected model group')
            faces[group] = []
        elif parts[0] == 'f':
            if len(parts) != 5 or any(len(p.split('/')) != 2 for p in parts[1:]):
                raise ValueError('Expected textured quads')
            if group is None:
                raise ValueError('Face without a group')
            faces[group].append(line)
    if not vertices or not texture or set(faces) != {'base', 'gun', 'action'} or any(not f for f in faces.values()):
        raise ValueError('Missing geometry')
    comment = '# Geometry by BluSunrize, original scale for a future two-block turret.' if full_size else '# Geometry by BluSunrize, scaled for the 1.7.10 prototype.'
    result = [comment] + vertices + texture
    for name in ('base', 'gun', 'action'):
        result += ['o ' + name] + faces[name]
    return '\n'.join(result) + '\n'


if __name__ == '__main__':
    source = (DIRECTORY / 'gun_turret_upstream.obj').read_text()
    (DIRECTORY / 'gun_turret_prototype.obj').write_text(convert(source), encoding='utf-8')
    (DIRECTORY / 'gun_turret_fullsize.obj').write_text(convert(source, full_size=True), encoding='utf-8')
