#!/usr/bin/env python3
"""
Package the compiled mod into the two release artifacts:

  ImmersiveEngineering-0.7.7.jar         client — no EventHelper dependency
  ImmersiveEngineering-0.7.7-server.jar  server — requires EventHelper

Usage: tools/package-jars.py <classes-dir> <output-dir>
"""
import os
import sys
import zipfile

VERSION = "11.0.0"
NAME = "ImmersiveEngineering"


def add_tree(archive, root, arc_root, skip=None):
    for dirpath, _, files in os.walk(root):
        for filename in files:
            path = os.path.join(dirpath, filename)
            rel = os.path.relpath(path, root)
            if skip and rel == skip:
                continue
            archive.write(path, os.path.join(arc_root, rel))


def build_jar(classes_dir, output_dir, server=False):
    jar_path = os.path.join(output_dir, f"{NAME}-{VERSION}" + ("-server.jar" if server else ".jar"))
    with zipfile.ZipFile(jar_path, "w", zipfile.ZIP_DEFLATED) as z:
        add_tree(z, classes_dir, "")
        # resources: client keeps the main mcmod.info; server overrides it
        add_tree(z, "src/main/resources", "", skip="mcmod.info" if server else None)
        if server:
            z.write("src/server/mcmod.info", "mcmod.info")
    return jar_path


def main():
    classes_dir = sys.argv[1] if len(sys.argv) > 1 else "/tmp/iebuild/out"
    output_dir = sys.argv[2] if len(sys.argv) > 2 else "build"
    os.makedirs(output_dir, exist_ok=True)

    for server in (False, True):
        path = build_jar(classes_dir, output_dir, server=server)
        with zipfile.ZipFile(path) as z:
            names = z.namelist()
            info = z.read("mcmod.info").decode("utf-8")
            deps = "EventHelper" if "EventHelper" in info else "none"
        print(f"{path}: {os.path.getsize(path)} bytes, "
              f"{len(names)} entries, {sum(1 for n in names if n.endswith('.class'))} classes, "
              f"mcmod.info deps: {deps}")


if __name__ == "__main__":
    main()
