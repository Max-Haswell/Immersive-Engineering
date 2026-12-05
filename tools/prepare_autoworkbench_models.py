#!/usr/bin/env python3
"""Split upstream material groups into Forge 1.7.10 OBJ object groups.

The original files are retained; this only reorders vertex declarations and faces.
No geometry, texture coordinates or face indices are changed.
"""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models/auto_workbench'
MATERIALS = ('workbench', 'assembler', 'conveyor')


def convert(text):
    declarations = []
    faces = {(material, size): [] for material in MATERIALS for size in (3, 4)}
    material = None
    for line in text.splitlines():
        if line.startswith(('v ', 'vt ', 'vn ')):
            declarations.append(line)
        elif line.startswith('usemtl '):
            material = line.split()[1]
            if material not in MATERIALS:
                raise ValueError('Unexpected material: ' + material)
        elif line.startswith('f '):
            if material is None:
                raise ValueError('Face has no material')
            size = len(line.split())-1
            if size not in (3, 4):
                raise ValueError('Only triangles and quads are supported')
            faces[material, size].append(line)
    if not declarations or any(not (faces[material, 3] or faces[material, 4]) for material in MATERIALS):
        raise ValueError('Model is missing geometry or a material group')
    result = ['# Geometry by BluSunrize; split by material for Forge 1.7.10.'] + declarations
    for material in MATERIALS:
        for size in (3, 4):
            if faces[material, size]:
                result.append('o ' + material + ('_triangles' if size == 3 else '_quads'))
                result.extend(faces[material, size])
    return '\n'.join(result) + '\n'


if __name__ == '__main__':
    for name in ('auto_workbench', 'auto_workbench_mirrored'):
        (DIRECTORY / (name + '_legacy.obj')).write_text(convert((DIRECTORY / (name + '.obj')).read_text()), encoding='utf-8')
