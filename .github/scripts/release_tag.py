#!/usr/bin/env python3
"""Choose an immutable version tag from the actual release artifacts."""
import json
import pathlib
import re
import sys
import zipfile


def version_tag(directory, branch):
    jars = sorted(pathlib.Path(directory).glob('*.jar'))
    if branch == 'arena/7b85b4be-immersive-engineering':
        clients = [p for p in jars if p.name.endswith('-client.jar')]
        servers = [p for p in jars if p.name.endswith('-server.jar')]
        if len(clients) != 1 or len(servers) != 1:
            raise ValueError('Expected exactly one client and one server JAR')
        match = re.fullmatch(r'Immersive\.Engineering-v(\d+\.\d+\.\d+)-client\.jar', clients[0].name)
        if not match or servers[0].name != 'Immersive.Engineering-v' + match.group(1) + '-server.jar':
            raise ValueError('Release artifact versions are invalid or do not match')
        version = match.group(1)
    else:
        if len(jars) != 1:
            raise ValueError('Expected exactly one JAR')
        with zipfile.ZipFile(jars[0]) as jar:
            metadata = json.loads(jar.read('mcmod.info').decode('utf-8'))
        mods = [m for m in metadata if m.get('modid', '').lower() == 'immersiveengineering']
        if len(mods) != 1:
            raise ValueError('Expected one Immersive Engineering metadata entry')
        version = mods[0].get('version', '')
        if not re.fullmatch(r'[0-9][0-9A-Za-z._+-]*', version):
            raise ValueError('Invalid or unexpanded mod version in JAR metadata')
    return 'v' + version


if __name__ == '__main__':
    try:
        print(version_tag(sys.argv[1], sys.argv[2]))
    except (ValueError, KeyError, OSError, zipfile.BadZipFile) as error:
        raise SystemExit(str(error))
