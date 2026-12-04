#!/usr/bin/env python3
"""Fast checks that do not need a running Minecraft server."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
METAL = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'


class RegressionChecks(unittest.TestCase):
    def test_fuel_math(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output,
                            str(METAL / 'DieselFuelMath.java'),
                            str(ROOT / 'tests/DieselFuelMathTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'DieselFuelMathTest'], check=True)

    def test_generator_uses_fuel_guard(self):
        source = (METAL / 'TileEntityDieselGenerator.java').read_text()
        self.assertIn('if(run && DieselFuelMath.isUsable(burnTime))', source)
        self.assertIn('DieselFuelMath.consumptionPerTick(burnTime)', source)
        handler = (ROOT / 'src/main/java/blusunrize/immersiveengineering/api/energy/DieselHandler.java').read_text()
        self.assertIn('return time==null ? 0 : time;', handler)

    def test_creative_capacitor_checks_loaded_block(self):
        source = (METAL / 'TileEntityCapacitorCreative.java').read_text()
        self.assertIn('if (worldObj.blockExists(xCoord+to.offsetX, yCoord+to.offsetY, zCoord+to.offsetZ))\n\t\t{', source)

    def test_steel_tools_resources_and_recipes(self):
        import struct
        tools = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/SteelTools.java'
        source = tools.read_text()
        recipes = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IERecipes.java').read_text()
        for name in ('Pickaxe', 'Axe', 'Shovel', 'Hoe', 'Sword'):
            self.assertIn('"steel' + name + '"', source)
            self.assertIn('SteelTools.' + name.lower(), recipes)
            texture = ROOT / ('src/main/resources/assets/immersiveengineering/textures/items/steel' + name + '.png')
            data = texture.read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), (16, 16))
            for lang in ('en_US', 'ru_RU'):
                text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
                self.assertIn('item.ImmersiveEngineering.steel' + name + '.name=', text)

    def test_steel_armor_resources_and_recipes(self):
        import struct
        source = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/SteelArmor.java').read_text()
        recipes = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IERecipes.java').read_text()
        for name in ('Helmet', 'Chestplate', 'Leggings', 'Boots'):
            self.assertIn('"steel' + name + '"', source)
            self.assertIn('SteelArmor.' + name.lower(), recipes)
            texture = ROOT / ('src/main/resources/assets/immersiveengineering/textures/items/steel' + name + '.png')
            data = texture.read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), (16, 16))
            for lang in ('en_US', 'ru_RU'):
                text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
                self.assertIn('item.ImmersiveEngineering.steel' + name + '.name=', text)
        for layer in (1, 2):
            data = (ROOT / ('src/main/resources/assets/immersiveengineering/textures/models/armor/steel_layer_' + str(layer) + '.png')).read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), (64, 32))

    def test_powerpack_registration_and_resources(self):
        import struct
        source = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/ItemPowerpack.java').read_text()
        self.assertIn('implements IEnergyContainerItem', source)
        self.assertIn('if (world.isRemote) return;', source)
        self.assertIn('target == pack', source)
        self.assertIn('target.stackSize != 1', source)
        self.assertIn('if (!simulate && accepted > 0)', source)
        self.assertIn('if (!simulate && extracted > 0)', source)
        self.assertIn('ItemPowerpack.register()', (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text())
        self.assertIn('ItemPowerpack.instance', (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IERecipes.java').read_text())
        for lang in ('en_US', 'ru_RU'):
            text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
            self.assertIn('item.ImmersiveEngineering.powerpack.name=', text)
        for path, size in [('textures/items/powerpack.png', (16, 16)), ('textures/models/armor/powerpack_layer_1.png', (64, 32))]:
            data = (ROOT / 'src/main/resources/assets/immersiveengineering' / path).read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), size)

    def test_earmuffs_machine_sound_scope(self):
        import struct
        sound = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/IESound.java').read_text()
        self.assertIn('player.getCurrentArmor(3)', sound)
        self.assertIn('ItemEarmuffs.instance ? 0.4f : 1.0f', sound)
        self.assertIn('return volume*volumeAjustment*earmuffs;', sound)
        for name, size in [('textures/items/earmuffs.png', (16, 16)), ('textures/models/armor/earmuffs_layer_1.png', (64, 32))]:
            data = (ROOT / 'src/main/resources/assets/immersiveengineering' / name).read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), size)
        for lang in ('en_US', 'ru_RU'):
            text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
            self.assertIn('item.ImmersiveEngineering.earmuffs.name=', text)
            self.assertIn('desc.ImmersiveEngineering.earmuffs.scope=', text)

    def test_faraday_rules_and_resources(self):
        import struct
        with tempfile.TemporaryDirectory() as output:
            source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/FaradayDamageRules.java'
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source),
                            str(ROOT / 'tests/FaradayDamageRulesTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'FaradayDamageRulesTest'], check=True)
        handler = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/EventHandler.java').read_text()
        self.assertIn('ItemFaradaySuit.protects(event.entityLiving, event.source)', handler)
        for name in ('Helmet', 'Chestplate', 'Leggings', 'Boots'):
            data = (ROOT / ('src/main/resources/assets/immersiveengineering/textures/items/faraday' + name + '.png')).read_bytes()
            self.assertEqual(data[:8], b'\x89PNG\r\n\x1a\n')
            self.assertEqual(struct.unpack('>II', data[16:24]), (16, 16))
            for lang in ('en_US', 'ru_RU'):
                text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
                self.assertIn('item.ImmersiveEngineering.faraday' + name + '.name=', text)

    def test_maintenance_kit_static_guards(self):
        import struct
        code = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui/ContainerMaintenanceKit.java').read_text()
        self.assertIn('slot.inventory == inventoryPlayer && slot.getSlotIndex() == kitIndex', code)
        self.assertIn('isKitSlot(slot) || (mode == 2 && button == kitIndex)', code)
        self.assertIn('world.isRemote || current == kit', code)
        self.assertIn('inventoryItemStacks.clear()', code)
        self.assertIn('boolean canTakeStack(EntityPlayer player) { return false; }', code)
        self.assertIn('boolean isItemValid(ItemStack stack) { return false; }', code)
        self.assertIn('"MaintenanceTool"', code)
        self.assertIn('if (!player.inventory.addItemStackToInventory(tool))', code)
        image = (ROOT / 'src/main/resources/assets/immersiveengineering/textures/items/maintenanceKit.png').read_bytes()
        self.assertEqual(image[:8], b'\x89PNG\r\n\x1a\n')
        self.assertEqual(struct.unpack('>II', image[16:24]), (16, 16))

    def test_garden_cloche_rules(self):
        source = METAL / 'GardenClocheLogic.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source),
                            str(ROOT / 'tests/GardenClocheLogicTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheLogicTest'], check=True)
        code = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('worldObj.isRemote', code)
        self.assertIn('GardenClocheLogic.canFit', code)
        self.assertIn('water.drain(1, true)', code)
        self.assertIn('energy.extractEnergy(8, false)', code)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/garden_cloche.png').is_file())

    def test_release_notes_do_not_show_commit_hash(self):
        commit = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
        with tempfile.TemporaryDirectory(dir=ROOT) as tmp:
            release = Path(tmp) / 'release-jars'
            release.mkdir()
            for kind in ('client', 'server'):
                (release / ('ImmersiveEngineering-v0.7.11-' + kind + '.jar')).touch()
            env = dict(os.environ, BRANCH='arena/7b85b4be-immersive-engineering',
                       COMMIT=commit, RUN_ID='1', RUN_ATTEMPT='1')
            subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')],
                           cwd=tmp, env=env, check=True, capture_output=True)
            notes = (release / 'RELEASE_NOTES.md').read_text()
            self.assertNotIn(commit[:7], notes)
            self.assertNotIn('Последний коммит', notes)
            self.assertIn('EventHelper', notes)
            self.assertIn('-client.jar', notes)
            self.assertIn('-server.jar', notes)


if __name__ == '__main__':
    unittest.main()
