import re
import struct
import unittest
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/blusunrize/immersiveengineering/common'
ASSETS = ROOT / 'src/main/resources/assets/immersiveengineering'

class StoneFormsTest(unittest.TestCase):
    def test_metadata_and_registration(self):
        stone = (JAVA / 'blocks/stone/BlockStoneDecoration.java').read_text()
        names = re.search(r'super\("stoneDecoration".*?ItemBlockIEBase.class,\s*(.*?)\);', stone, re.S).group(1)
        self.assertEqual(re.findall(r'"([^"]+)"', names), ['hempcrete','cokeBrick','blastBrick','coalCoke','concrete','concreteTile','blastBrickReinforced','concreteLeaded','alloyBrick'])
        content = (JAVA / 'IEContent.java').read_text()
        names = re.search(r'new BlockIESlabs\("stoneSlab", "stoneDecoration_", Material.rock, (.*?)\)', content).group(1)
        self.assertEqual(re.findall(r'"([^"]+)"', names), ['hempcrete','concrete','concreteTile','concreteLeaded','alloyBrick','cokeBrick','blastBrick','blastBrickReinforced'])
        self.assertIn('int[] stoneMeta = {7,8,1,2,6};', (JAVA / 'IERecipes.java').read_text())
        for lang in ['en_US', 'ru_RU']:
            text = (ASSETS / 'lang' / (lang+'.lang')).read_text()
            for key in ['stoneDecoration.concreteLeaded','stoneDecoration.alloyBrick','concreteLeadedStairs','hempcreteStairs','stoneSlab.concreteLeaded','stoneSlab.alloyBrick','stoneSlab.cokeBrick','stoneSlab.blastBrick','stoneSlab.blastBrickReinforced']:
                self.assertIn('tile.ImmersiveEngineering.'+key+'.name=', text)

    def test_new_textures_are_valid_png(self):
        for name in ['concreteLeaded', 'alloyBrick']:
            data = (ASSETS / 'textures/blocks' / ('stoneDecoration_'+name+'.png')).read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            offset = 8
            while offset < len(data):
                size = struct.unpack('>I', data[offset:offset+4])[0]
                typ = data[offset+4:offset+8]
                body = data[offset+8:offset+8+size]
                crc = struct.unpack('>I', data[offset+8+size:offset+12+size])[0]
                self.assertEqual(zlib.crc32(typ+body) & 0xffffffff, crc)
                if typ == b'IHDR': self.assertEqual(struct.unpack('>II', body[:8]), (16,16))
                if typ == b'IDAT': self.assertEqual(len(zlib.decompress(body)), 16*(1+16*3))
                offset += 12+size
            self.assertEqual(offset, len(data))

if __name__ == '__main__': unittest.main()
