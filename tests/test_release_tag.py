#!/usr/bin/env python3
"""Checks for deriving release tags without publishing a release."""
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('release_tag', ROOT / '.github/scripts/release_tag.py')
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class ReleaseTagTests(unittest.TestCase):
    def test_paired_distribution_versions(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / 'Immersive.Engineering-v0.8.133-client.jar').touch()
            server = root / 'Immersive.Engineering-v0.8.133-server.jar'
            server.touch()
            self.assertEqual(module.version_tag(root, 'arena/7b85b4be-immersive-engineering'), 'v0.8.133')
            server.rename(root / 'Immersive.Engineering-v0.8.134-server.jar')
            with self.assertRaises(ValueError):
                module.version_tag(root, 'arena/7b85b4be-immersive-engineering')

    def test_other_branch_metadata_and_invalid_version(self):
        with tempfile.TemporaryDirectory() as directory:
            jar = Path(directory) / 'ImmersiveEngineering.jar'
            for version, expected in [('0.12-98', 'v0.12-98'), ('${version}', None)]:
                with zipfile.ZipFile(jar, 'w') as z:
                    z.writestr('mcmod.info', json.dumps([{'modid': 'immersiveengineering', 'version': version}]))
                if expected:
                    self.assertEqual(module.version_tag(directory, 'master'), expected)
                else:
                    with self.assertRaises(ValueError):
                        module.version_tag(directory, 'master')

    def test_existing_tag_check(self):
        workflow = (ROOT / '.github/workflows/release.yml').read_text()
        self.assertIn('git ls-remote --exit-code --tags origin', workflow)
        self.assertNotIn('tag="mc${mc_version}-build-', workflow)


if __name__ == '__main__':
    unittest.main()
