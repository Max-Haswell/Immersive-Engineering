#!/usr/bin/env python3
"""Split BluSunrize's original shield pane into a separate transparent render group."""
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/immersiveengineering/models'
PANE = 'f 57/46 58/35 59/34 60/47'


def convert(text):
    if text.count(PANE) != 1 or text.count('\no flash\n') != 1:
        raise ValueError('Unexpected shield model')
    return text.replace(PANE + '\n', '', 1).replace('\no flash\n', '\no shield_glass\n' + PANE + '\n\no flash\n', 1)


if __name__ == '__main__':
    (DIRECTORY / 'shield_render_legacy.obj').write_text(convert((DIRECTORY / 'shield_legacy.obj').read_text()), encoding='utf-8')
