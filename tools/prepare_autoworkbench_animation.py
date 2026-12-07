#!/usr/bin/env python3
"""Split the upstream animated workbench OBJ into 1.7.10-compatible groups.

The Blender-authored geometry and vertex/UV/normal indices are retained verbatim;
triangles and quads are separated because the legacy Forge loader cannot mix them.
"""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/auto_workbench'
PARTS = ('pressLift', 'blueprint', 'drill', 'press', 'lift')


def convert(text):
    declarations, faces = [], {(name, size): [] for name in PARTS for size in (3, 4)}
    part = None
    for line in text.splitlines():
        if line.startswith(('v ', 'vt ', 'vn ')):
            declarations.append(line)
        elif line.startswith('o '):
            part = line.split()[1]
            if part not in PARTS:
                raise ValueError('Unexpected animated part: ' + part)
        elif line.startswith('f '):
            size = len(line.split()) - 1
            if part is None or size not in (3, 4):
                raise ValueError('Invalid animated face')
            faces[part, size].append(line)
    if not declarations or any(not (faces[name, 3] or faces[name, 4]) for name in PARTS):
        raise ValueError('Missing animated geometry')
    result = ['# Animated geometry by BluSunrize; split for Forge 1.7.10.'] + declarations
    for name in PARTS:
        for size in (3, 4):
            if faces[name, size]:
                result.append('o ' + name + ('_triangles' if size == 3 else '_quads'))
                result.extend(faces[name, size])
    return '\n'.join(result) + '\n'


if __name__ == '__main__':
    (DIRECTORY / 'auto_workbench_animated_legacy.obj').write_text(
        convert((DIRECTORY / 'auto_workbench_animated.obj').read_text()), encoding='utf-8')
