#!/usr/bin/env python3
"""Create Russian release notes from the actual built filenames and commit."""
import os
import pathlib
import re
import subprocess

branch = os.environ['BRANCH']
commit = os.environ['COMMIT']
run_id = os.environ['RUN_ID']
run_attempt = os.environ['RUN_ATTEMPT']
files = sorted(pathlib.Path('release-jars').glob('*.jar'))
if not files:
    raise SystemExit('No release JARs found')
message = subprocess.check_output(['git', 'log', '-1', '--format=%B', commit], text=True)
subject = ' '.join(message.splitlines()[0].split())
repository = os.environ.get('GITHUB_REPOSITORY', 'Max-Haswell/Immersive-Engineering')

CHANGE_TYPES = frozenset(('Добавлено', 'Изменено', 'Исправлено', 'Удалено', 'Проверено', 'Ограничение'))


def change_table(entries):
    """Render each reviewed bullet separately, accepting legacy category tags."""
    rows = []
    for line in entries.splitlines():
        if not line.strip():
            continue
        text = line.strip()[2:].strip()
        entry_commit = commit
        reference = re.match(r'^\[commit:([0-9a-f]{40})\]\s+(.*)$', text)
        if reference:
            entry_commit, text = reference.groups()
        elif text.startswith('[commit:'):
            raise SystemExit('Invalid release note commit reference')
        match = re.match(r'^\[([^\]]+)\](?:\s+|$)(.*)$', text)
        if match and match.group(1) in CHANGE_TYPES:
            text = match.group(2)
        text = text.strip()
        if not text:
            raise SystemExit('Release change descriptions must not be empty')
        # Escape Markdown table separators without removing legitimate inline formatting.
        text = text.replace('|', '&#124;')
        rows.append('| {number} | {description} | [{short}](https://github.com/{repository}/commit/{commit}) |'
                    .format(number=len(rows)+1, description=text,
                            short=entry_commit[:7], repository=repository, commit=entry_commit))
    if not rows:
        raise SystemExit('Release changes must not be empty')
    return '| # | Описание изменения | Коммит |\n|---|---|---|\n' + '\n'.join(rows)


def changes_for_version(version):
    """Prefer reviewed, version-specific notes; fall back to commit-body bullets."""
    root = pathlib.Path(os.environ.get('RELEASE_NOTES_DIR', pathlib.Path(__file__).resolve().parents[1] / 'release-notes'))
    notes = root / (version + '.md')
    if notes.is_file():
        text = notes.read_text(encoding='utf-8').strip()
        if not text or not all(line.startswith('- ') and line[2:].strip() for line in text.splitlines() if line.strip()):
            raise SystemExit('Release change notes must be a non-empty Markdown bullet list')
        return text
    entries = [line.strip() for line in message.splitlines()[1:] if line.strip().startswith('- ')]
    return '\n'.join(entries) if entries else '- ' + subject.rstrip('.') + '.'
if branch in ('1.7.10', 'arena/7b85b4be-immersive-engineering'):
    clients = [p.name for p in files if p.name.endswith('-client.jar')]
    servers = [p.name for p in files if p.name.endswith('-server.jar')]
    if len(clients) != 1 or len(servers) != 1:
        raise SystemExit('Expected exactly one client JAR and one server JAR')
    match = re.fullmatch(r'Immersive\.Engineering-v(.+)-client\.jar', clients[0])
    if not match or servers[0] != 'Immersive.Engineering-v' + match.group(1) + '-server.jar':
        raise SystemExit('Client and server release versions do not match')
    version = match.group(1)
    title = 'Immersive Engineering - v{}'.format(version)
    body = '''### Внесённые изменения

{changes}

---

### Установка

1. Установите Minecraft 1.7.10 и совместимый Forge (сборка использует Forge 10.13.4.1614).
2. На клиенте поместите `{client}` в папку `mods`.
3. На сервере поместите `{server}` в папку `mods` вместо клиентского JAR.
4. Установите на сервер [EventHelper](https://github.com/Max-Haswell/EventHelper/releases). Клиентская сборка не требует EventHelper.
5. Удалите предыдущие версии Immersive Engineering на клиенте и сервере, если таковые имеются.

'''.format(version=version, changes=change_table(changes_for_version(version)), client=clients[0], server=servers[0])
else:
    if len(files) != 1:
        raise SystemExit('Expected exactly one Minecraft 1.12.2 JAR')
    title = 'Immersive Engineering - Minecraft 1.12.2 (сборка {})'.format(run_id)
    body = '''### Внесённые изменения

{changes}

---

### Установка

Установите Minecraft 1.12.2 и совместимый Forge, затем поместите `{jar}` в папку `mods` и удалите предыдущую версию мода.

'''.format(changes=change_table('- ' + subject), jar=files[0].name)
pathlib.Path('release-jars/RELEASE_NOTES.md').write_text(body, encoding='utf-8')
print(title)
