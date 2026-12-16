#!/usr/bin/env python3
"""Fast checks that do not need a running Minecraft server."""
import os
import json
import hashlib
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
METAL = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'


class RegressionChecks(unittest.TestCase):
    def test_two_block_master_world_write(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))
        stubs += [p for p in (ROOT/'tests/two_block_resolver_stubs').rglob('*.java') if p.name!='World.java']
        stubs += list((ROOT/'tests/two_block_dummy_block_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/two_block_world_write_stubs/net/minecraft/init/Blocks.java']
        stubs += list((ROOT/'tests/two_block_master_write_stubs').rglob('*.java'))
        names=('TwoBlockMachineLayout','TwoBlockMachineLink','TwoBlockMachinePart','TwoBlockMachineLinkStorage','TwoBlockMachineResolver','TileEntityTwoBlockMachineDummy','TwoBlockWorldWriteGuard','TwoBlockDummyFactoryCapture','TwoBlockMasterFactoryCapture','TwoBlockDummyInteraction','TwoBlockPlayerRemoval','TwoBlockForgePlacementEvent','TwoBlockTeslaItemPlacement','TwoBlockTurretItemPlacement','BlockTwoBlockMachineDummy','TwoBlockDummyWorldWrite','TwoBlockMasterWorldWrite','TwoBlockTransactionGuard','TwoBlockPlacementTransaction','TwoBlockRemovalTransaction','TwoBlockPlacementPreflight','TwoBlockPlayerPlacement')
        sources=[METAL/(name+'.java') for name in names]+[ROOT/'src/main/java/blusunrize/immersiveengineering/client/render/TeslaPairView.java',ROOT/'src/main/java/blusunrize/immersiveengineering/client/render/TurretPairView.java',ROOT/'tests/TwoBlockTeslaPairViewTest.java',ROOT/'tests/TwoBlockMasterWorldWriteTest.java',ROOT/'tests/TwoBlockWorldPlacementIntegrationTest.java',ROOT/'tests/TwoBlockPlayerPlacementTest.java',ROOT/'tests/TwoBlockPlayerRemovalTest.java',METAL/'ItemBlockTeslaCoil.java',METAL/'ItemBlockGunTurretPrototype.java',ROOT/'tests/TeslaCoilPlacementTest.java',ROOT/'tests/GunTurretPlacementTest.java',ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretMotionEnvelope.java',ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretPoseClearance.java',ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretMotionWorldClearance.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockMasterWorldWriteTest'],check=True)
            subprocess.run(['java','-cp',output,'TwoBlockTeslaPairViewTest'],check=True)
            subprocess.run(['java','-cp',output,'blusunrize.immersiveengineering.common.blocks.metal.TwoBlockPlayerRemovalTest'],check=True)
            subprocess.run(['java','-cp',output,'TwoBlockWorldPlacementIntegrationTest'],check=True)
            subprocess.run(['java','-cp',output,'blusunrize.immersiveengineering.common.blocks.metal.TeslaCoilPlacementTest'],check=True)
            subprocess.run(['java','-cp',output,'blusunrize.immersiveengineering.common.blocks.metal.GunTurretPlacementTest'],check=True)
            subprocess.run(['java','-cp',output,'blusunrize.immersiveengineering.common.blocks.metal.TwoBlockPlayerPlacementTest'],check=True)

    def test_two_block_dummy_world_write(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))
        stubs += [p for p in (ROOT/'tests/two_block_resolver_stubs').rglob('*.java') if p.name!='World.java']
        stubs += list((ROOT/'tests/two_block_dummy_block_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_world_write_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_dummy_removal_stubs').rglob('*.java'))
        names=('TwoBlockMachineLayout','TwoBlockMachineLink','TwoBlockMachinePart','TwoBlockMachineLinkStorage','TwoBlockMachineResolver','TileEntityTwoBlockMachineDummy','TwoBlockWorldWriteGuard','TwoBlockDummyFactoryCapture','TwoBlockTransactionGuard','TwoBlockDummyInteraction','BlockTwoBlockMachineDummy','TwoBlockDummyWorldWrite')
        sources=[METAL/(name+'.java') for name in names]+[ROOT/'tests/TwoBlockDummyWorldWriteTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockDummyWorldWriteTest'],check=True)

    def test_two_block_dummy_block(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_resolver_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_dummy_block_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_dummy_removal_stubs').rglob('*.java'))
        sources=[METAL/'TwoBlockMachineLayout.java',METAL/'TwoBlockMachineLink.java',METAL/'TwoBlockMachinePart.java',METAL/'TwoBlockMachineLinkStorage.java',METAL/'TwoBlockMachineResolver.java',METAL/'TileEntityTwoBlockMachineDummy.java',METAL/'TwoBlockWorldWriteGuard.java',METAL/'TwoBlockDummyFactoryCapture.java',METAL/'TwoBlockTransactionGuard.java',METAL/'TwoBlockDummyInteraction.java',METAL/'BlockTwoBlockMachineDummy.java',METAL/'ItemBlockTwoBlockMachineDummy.java',ROOT/'tests/TwoBlockDummyBlockTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockDummyBlockTest'],check=True)
        content=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('ItemBlockTwoBlockMachineDummy.class, "twoBlockMachineDummy"',content)

    def test_two_block_dummy_tile(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_resolver_stubs').rglob('*.java'))
        stubs += list((ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/entity').rglob('*.java'))+[ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/item/Item.java',ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/item/ItemStack.java']
        sources=[METAL/'TwoBlockMachineLayout.java',METAL/'TwoBlockMachineLink.java',METAL/'TwoBlockMachinePart.java',METAL/'TwoBlockMachineLinkStorage.java',METAL/'TwoBlockMachineResolver.java',METAL/'TileEntityTwoBlockMachineDummy.java',ROOT/'tests/TwoBlockDummyTileTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockDummyTileTest'],check=True)
        content=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('registerTile(blusunrize.immersiveengineering.common.blocks.metal.TileEntityTwoBlockMachineDummy.class)',content)

    def test_two_block_visual_geometry(self):
        arc=ROOT/'src/main/java/blusunrize/immersiveengineering/client/render/TeslaArcGeometry.java'
        sources=[METAL/'TwoBlockMachineLayout.java',arc,ROOT/'src/main/java/blusunrize/immersiveengineering/client/render/TeslaModelRotation.java',ROOT/'tests/TwoBlockVisualGeometryTest.java']
        model=ROOT/'src/main/resources/assets/immersiveengineering/models/tesla_coil/teslacoil_fullsize.obj'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockVisualGeometryTest',str(model)],check=True)

    def test_two_block_removal_transaction(self):
        sources=[METAL/'TwoBlockTransactionGuard.java',METAL/'TwoBlockPlacementTransaction.java',METAL/'TwoBlockRemovalTransaction.java',ROOT/'tests/TwoBlockRemovalTransactionTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockRemovalTransactionTest'],check=True)

    def test_two_block_machine_resolver(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))+list((ROOT/'tests/two_block_resolver_stubs').rglob('*.java'))
        stubs += list((ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/entity').rglob('*.java'))+[ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/item/Item.java',ROOT/'tests/two_block_dummy_block_stubs/net/minecraft/item/ItemStack.java']
        sources=[METAL/'TwoBlockMachineLayout.java',METAL/'TwoBlockMachineLink.java',METAL/'TwoBlockMachinePart.java',METAL/'TwoBlockMachineLinkStorage.java',METAL/'TwoBlockMachineResolver.java',ROOT/'tests/TwoBlockMachineResolverTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockMachineResolverTest'],check=True)

    def test_two_block_machine_link(self):
        stubs=list((ROOT/'tests/two_block_link_stubs').rglob('*.java'))
        sources=[METAL/'TwoBlockMachineLayout.java',METAL/'TwoBlockMachineLink.java',ROOT/'tests/TwoBlockMachineLinkTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockMachineLinkTest'],check=True)

    def test_two_block_placement_preflight(self):
        stubs=list((ROOT/'tests/two_block_preflight_stubs').rglob('*.java'))
        sources=[METAL/'TwoBlockMachineLayout.java',METAL/'TwoBlockPlacementPreflight.java',ROOT/'tests/TwoBlockPlacementPreflightTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockPlacementPreflightTest'],check=True)

    def test_two_block_placement_transaction(self):
        sources=[METAL/'TwoBlockTransactionGuard.java',METAL/'TwoBlockPlacementTransaction.java',ROOT/'tests/TwoBlockPlacementTransactionTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockPlacementTransactionTest'],check=True)

    def test_two_block_machine_layout(self):
        sources=[METAL/'TwoBlockMachineLayout.java',ROOT/'tests/TwoBlockMachineLayoutTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'TwoBlockMachineLayoutTest'],check=True)

    def test_energy_conversion_and_station_display(self):
        base=ROOT / 'src/main/java/blusunrize/immersiveengineering/common'
        sources=[base/'util/compat/EnergyConversionMath.java',base/'blocks/metal/EnergyChargeDisplay.java',ROOT/'tests/EnergyConversionAndDisplayTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'EnergyConversionAndDisplayTest'],check=True)
        compat=(base/'util/compat/ModCompatability.java').read_text()
        self.assertIn('EnergyConversionMath.euToRf(eu,Config.getInt("euConversion"))',compat)
        station=(base/'blocks/metal/TileEntityChargingStation.java').read_text()
        self.assertIn('EnergyChargeDisplay.fraction(',station)
        self.assertIn('EnergyChargeDisplay.decile(',station)
        self.assertNotIn('(10*container.getEnergyStored(inventory))/max',station)

    def test_ic2_energy_transfer_accounting(self):
        root=ROOT / 'src/main/java/blusunrize/immersiveengineering'
        helper=root / 'common/util/compat/IC2EnergyTransfer.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output,str(helper),str(ROOT/'tests/IC2EnergyTransferTest.java')],check=True)
            subprocess.run(['java','-cp',output,'IC2EnergyTransferTest'],check=True)
        self.assertIn('IC2EnergyTransfer.accepted', (root/'common/util/compat/IC2Helper.java').read_text())
        connector=(root/'common/blocks/metal/TileEntityConnectorLV.java').read_text()
        self.assertIn('IC2EnergyTransfer.chargedRF(toAccept, ratio, acceptedEU)',connector)
        self.assertIn('if (ratio <= 0) return 0;',connector)
        self.assertIn('IC2EnergyTransfer.receivableRF(this.getMaxInput(), this.energyStored, ratio, amount)',connector)
        self.assertIn('this.markDirty();',connector.split('public double injectEnergy(',1)[1])

    def test_energy_storage_boundaries(self):
        energy=ROOT / 'src/main/java/cofh/api/energy'
        sources=[ROOT / 'tests/energy_storage_stubs/net/minecraft/nbt/NBTTagCompound.java',
                 energy / 'IEnergyStorage.java', energy / 'EnergyStorage.java', ROOT / 'tests/EnergyStorageBoundaryTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'EnergyStorageBoundaryTest'],check=True)

    def test_stone_forms_and_protected_slab_lifecycle(self):
        for name in ('test_stone_forms.py', 'test_slab_interaction.py', 'test_slab_removal.py'):
            subprocess.run([os.environ.get('PYTHON', 'python3'), str(ROOT / 'tests' / name)], check=True)

    def test_release_notes_explicit_commits(self):
        with tempfile.TemporaryDirectory() as output:
            root=Path(output); (root/'release-jars').mkdir(); (root/'notes').mkdir()
            for name in ('client','server'):
                (root/'release-jars'/('Immersive.Engineering-v0.8.137-'+name+'.jar')).touch()
            old='a73328928819a3899db731617d63aecc4f8ad380'
            (root/'notes/0.8.137.md').write_text('- [commit:'+old+'] Первый пункт.\n- Новый пункт.\n')
            subprocess.run(['git','init','-q',str(root)],check=True)
            subprocess.run(['git','-C',str(root),'-c','user.name=Test','-c','user.email=test@example.invalid','commit','-q','--allow-empty','-m','Test'],check=True)
            current=subprocess.check_output(['git','-C',str(root),'rev-parse','HEAD'],text=True).strip()
            env=dict(os.environ,BRANCH='arena/7b85b4be-immersive-engineering',COMMIT=current,RUN_ID='1',RUN_ATTEMPT='1',RELEASE_NOTES_DIR=str(root/'notes'))
            subprocess.run(['python3',str(ROOT/'.github/scripts/release_notes.py')],cwd=root,env=env,check=True,stdout=subprocess.DEVNULL)
            text=(root/'release-jars/RELEASE_NOTES.md').read_text()
            self.assertIn('[a733289](https://github.com/Max-Haswell/Immersive-Engineering/commit/'+old+')',text)
            self.assertIn('['+current[:7]+'](https://github.com/Max-Haswell/Immersive-Engineering/commit/'+current+')',text)
            self.assertNotIn('[commit:',text)

    def test_version_tags_use_artifact_version_and_reject_mismatches(self):
        import importlib.util
        import json
        import zipfile
        spec = importlib.util.spec_from_file_location('release_tag', ROOT / '.github/scripts/release_tag.py')
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        with tempfile.TemporaryDirectory() as output:
            out = Path(output)
            (out / 'Immersive.Engineering-v0.8.133-client.jar').touch()
            (out / 'Immersive.Engineering-v0.8.133-server.jar').touch()
            self.assertEqual(module.version_tag(out, 'arena/7b85b4be-immersive-engineering'), 'v0.8.133')
            (out / 'Immersive.Engineering-v0.8.133-server.jar').rename(out / 'Immersive.Engineering-v0.8.134-server.jar')
            with self.assertRaises(ValueError):
                module.version_tag(out, 'arena/7b85b4be-immersive-engineering')
        with tempfile.TemporaryDirectory() as output:
            jar = Path(output) / 'ImmersiveEngineering.jar'
            with zipfile.ZipFile(jar, 'w') as z:
                z.writestr('mcmod.info', json.dumps([{'modid': 'immersiveengineering', 'version': '0.12-98'}]))
            self.assertEqual(module.version_tag(output, 'master'), 'v0.12-98')
        workflow = (ROOT / '.github/workflows/release.yml').read_text()
        self.assertIn('git ls-remote --exit-code --tags origin', workflow)
        self.assertNotIn('tag="mc${mc_version}-build-', workflow)

    def test_sorter_partial_routing_and_remainder(self):
        source = (METAL / 'TileEntityConveyorSorter.java').read_text()
        method = source.split('\tpublic void routeItem(', 1)[1].split('\n\tprivate static int[] normalizeSideFilter', 1)[0]
        harness = r"""public class SorterRoutingTest {
 static class ItemStack {int size; ItemStack(int n){size=n;} ItemStack copy(){return new ItemStack(size);}}
 static class EntityItem {double motionX,motionY,motionZ; ItemStack stack; EntityItem(World w,double x,double y,double z,ItemStack s){stack=s;}}
 static class ForgeDirection {int offsetX,offsetY,offsetZ; static ForgeDirection getOrientation(int s){return new ForgeDirection();}}
 static class World {boolean isRemote=false; int dropped=0; java.util.Random rand=new java.util.Random(){public int nextInt(int n){return 0;}}; void spawnEntityInWorld(EntityItem e){dropped+=e.stack.size;}}
 World worldObj=new World(); int xCoord,yCoord,zCoord; int[] accepted=new int[6];
 Integer[][] getValidOutputs(int side,ItemStack s,boolean a,boolean b){return new Integer[][]{{},{},{2,3},{}};}
 ItemStack outputItemToInv(ItemStack s,int side){if(s==null)return null; int n=Math.min(s.size,16-accepted[side]); accepted[side]+=n; return n==s.size?null:new ItemStack(s.size-n);}
 public void routeItem(""" + method + r"""
 public static void main(String[] args){SorterRoutingTest p=new SorterRoutingTest();p.routeItem(0,new ItemStack(64));
 if(p.accepted[2]!=16 || p.accepted[3]!=16 || p.worldObj.dropped!=32) throw new AssertionError("items not conserved");}
}"""
        with tempfile.TemporaryDirectory() as output:
            java = Path(output) / 'SorterRoutingTest.java'
            java.write_text(harness)
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(java)], check=True)
            subprocess.run(['java', '-cp', output, 'SorterRoutingTest'], check=True)

    def test_audit_network_and_inventory_guards(self):
        assembler = (METAL / 'TileEntityAssembler.java').read_text()
        self.assertIn('r < 0 || r >= this.patterns.length', assembler)
        self.assertIn('slot < 0 || slot >= 9 || seen[slot]', assembler)
        self.assertIn('System.arraycopy(updated, 0, pattern.inv, 0, updated.length)', assembler)
        sorter = (METAL / 'TileEntityConveyorSorter.java').read_text()
        self.assertIn('finally { this.isRouting = false; }', sorter)
        self.assertIn('normalizeSideFilter(nbt.getIntArray("sideFilter"))', sorter)
        net = (ROOT / 'src/main/java/com/gamerforea/immersiveengineering/NetworkMessageHandler.java').read_text()
        self.assertIn('sorter != tile || Protection.cantInteract', net)
        self.assertIn('assembler != tile || Protection.cantInteract', net)
        util = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/Utils.java').read_text()
        self.assertIn('if(inventory.isItemValidForSlot(i, stack) && OreDictionary.itemMatches', util)
        shader = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/network/MessageMinecartShaderSync.java').read_text()
        server = shader.split('class HandlerServer', 1)[1].split('class HandlerClient', 1)[0]
        self.assertIn('message.request && player.dimension == message.dimension', server)
        self.assertIn('sendTo(new MessageMinecartShaderSync(entity, properties), player)', server)
        self.assertNotIn('sendToAll(', server)

    def test_shield_original_assets_and_hand_scale(self):
        assets = ROOT / 'src/main/resources/assets/immersiveengineering'
        # Exact bytes from upstream 1.12.2 commit e7563329ddc61589ba552c17fc86e2a6e36fb408.
        for path, digest in (
            ('models/shield_legacy.obj', '67240f33d4d6f6c2539f3d842f317ba89dc1fdff86a1ac8c24b7a0ad7a382298'),
            ('textures/items/shield.png', '7535585e73cbb8619cecbe1064b5e26ca0e19e347ba26918db0992079a764c2c'),
        ):
            self.assertEqual(hashlib.sha256((assets / path).read_bytes()).hexdigest(), digest)
        renderer = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/ItemRenderEngineersShield.java').read_text()
        self.assertNotIn('GL11.glScalef(.8f, .8f, .8f)', renderer)
        self.assertIn('GL11.glScalef(.62f, .62f, .62f)', renderer)
        self.assertIn('GL11.glScalef(.6f, .6f, .6f)', renderer)
        first = renderer.split('else if (type == ItemRenderType.EQUIPPED_FIRST_PERSON)', 1)[1].split('\n\t\telse\n', 1)[0]
        self.assertIn('GL11.glScalef(1.45f, 1.45f, 1.45f)', first)
        self.assertIn('GL11.glRotatef(60, 0, 1, 0)', first)
        self.assertIn('GL11.glTranslatef(.38f, .70f, .5f)', first)
        self.assertIn('isRaised(stack, data)', first)
        self.assertIn('GL11.glTranslatef(-.60f, 1.25f, -.40f)', first)
        self.assertIn('GL11.glRotatef(45, 0, 1, 0)', first)
        # Approximate neutral vanilla 1.7 first-person transform, including Forge's
        # equipped-block helper. The glass centre should land near the crosshair.
        import math
        c = math.sqrt(.5)
        x, y, z = .125, .375, 0
        x, y, z = 1.45*x, 1.45*y, 1.45*z
        x, z = c*(x+z), c*(-x+z)
        x, y, z = x-.60-.5, y+1.25-.5, z-.40-.5
        x, z = c*(x+z), c*(-x+z)
        x, y, z = .56+.4*x, -.52+.4*y, -.72+.4*z
        self.assertLess(abs(x), .025)
        self.assertLess(abs(y), .025)
        self.assertTrue(-.9 < z < -.5)

    def test_shield_render_split_and_gl_state(self):
        import importlib.util
        tool = ROOT / 'tools/prepare_shield_legacy_model.py'
        spec = importlib.util.spec_from_file_location('shield_legacy_model', tool)
        module = importlib.util.module_from_spec(spec); spec.loader.exec_module(module)
        models = ROOT / 'src/main/resources/assets/immersiveengineering/models'
        original = (models / 'shield_legacy.obj').read_text()
        converted = module.convert(original)
        self.assertEqual(converted, (models / 'shield_render_legacy.obj').read_text())
        self.assertEqual(converted.count(module.PANE), 1)
        shield, pane = converted.split('o shield_glass\n')
        pane, rest = pane.split('\no flash\n')
        self.assertNotIn(module.PANE, shield)
        self.assertEqual(pane.strip(), module.PANE)
        self.assertEqual(sorted(line for line in original.splitlines() if line.startswith('f ')),
                         sorted(line for line in converted.splitlines() if line.startswith('f ')))
        self.assertEqual([line for line in original.splitlines() if line.startswith(('v ', 'vt ', 'vn '))],
                         [line for line in converted.splitlines() if line.startswith(('v ', 'vt ', 'vn '))])
        with self.assertRaises(ValueError): module.convert('o unexpected\nv 0 0 0\nf 1 1 1')
        with self.assertRaises(ValueError): module.convert('v 0 0 0\nf 1 1 1')
        with self.assertRaises(ValueError): module.convert('o lift\nv 0 0 0\nf 1 1 1 1 1')
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render'
        sources = list((ROOT / 'tests/shield_render_stubs').rglob('*.java')) + [root / 'ItemRenderEngineersShield.java', ROOT / 'tests/ShieldRendererTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'ShieldRendererTest'], check=True)

    def test_update_checker_policy_and_config(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        sources = list((ROOT / 'tests/update_stubs').rglob('*.java'))
        sources += list((root / 'common/util/update').glob('*.java')) + [ROOT / 'tests/update/UpdateCheckerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'blusunrize.immersiveengineering.common.util.update.UpdateCheckerTest'], check=True)
            subprocess.run(['java', '-Duser.language=ru', '-Duser.country=RU', '-cp', output, 'blusunrize.immersiveengineering.common.util.update.UpdateCheckerTest'], check=True)
            subprocess.run(['java', '-Duser.language=en', '-Dhaswellcore.language=ru', '-cp', output, 'blusunrize.immersiveengineering.common.util.update.UpdateCheckerTest'], check=True)
            subprocess.run(['java', '-Duser.language=ru', '-Dhaswellcore.language=en', '-cp', output, 'blusunrize.immersiveengineering.common.util.update.UpdateCheckerTest'], check=True)
        update_checker=(root / 'common/util/update/UpdateChecker.java').read_text()
        logger=(root / 'common/util/IELogger.java').read_text()
        self.assertIn('report(current,latest,logUpdate?loggingLocale():null,logUpdate)', update_checker)
        self.assertIn('if(logUpdate) IELogger.warn(updateMessage(latest,current,locale))', update_checker)
        self.assertIn('log(Level.WARN, object)', logger)
        self.assertNotIn('IELogger.info(', update_checker)
        config=(root / 'common/Config.java').read_text()
        mod=(root / 'ImmersiveEngineering.java').read_text()
        client=(root / 'client/ClientEventHandler.java').read_text()
        self.assertIn('"Check for Updates", true', config)
        preinit=mod.split('public void preInit(',1)[1].split('public void init(',1)[0]
        started=mod.split('public void serverStarted(',1)[1].split('public static CreativeTabs',1)[0]
        self.assertNotIn('UpdateChecker.start', preinit)
        self.assertIn('FMLCommonHandler.instance().getSide()==Side.SERVER', started)
        self.assertIn('UpdateChecker.start(Config.getBoolean("checkForUpdates"), VERSION, true)', started)
        player_tick=client.split('public void onPlayerTick(',1)[1].split('boolean pressed =',1)[0]
        self.assertIn('event.player!=null', player_tick)
        self.assertIn('event.player==ClientUtils.mc().thePlayer', player_tick)
        self.assertIn('event.player.worldObj==ClientUtils.mc().theWorld', player_tick)
        self.assertIn('UpdateChecker.start(Config.getBoolean("checkForUpdates"), ImmersiveEngineering.VERSION, false)', player_tick)
        self.assertIn('event.player.addChatMessage', client)
        self.assertIn('updateNotified=true', client)
        self.assertIn('UpdateChecker.displayVersion(update)', client)
        self.assertIn('UpdateChecker.displayVersion(ImmersiveEngineering.VERSION)', client)
        self.assertIn('ClickEvent.Action.OPEN_URL', client)
        self.assertIn('new net.minecraft.util.ChatComponentText("Immersive Engineering")', player_tick)
        self.assertIn('ChatComponentTranslation("ie.chat.info.updateAvailable", prefix, latest, installed, link)', player_tick)
        for color in ('GOLD','YELLOW','WHITE','AQUA'):
            self.assertIn('EnumChatFormatting.'+color, player_tick)
        self.assertIn('setUnderlined(true)', player_tick)
        for language in ('ru_RU', 'en_US'):
            lines=(ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + language + '.lang')).read_text().splitlines()
            templates=[line.split('=',1)[1] for line in lines if line.startswith('ie.chat.info.updateAvailable=')]
            self.assertEqual(len(templates), 1)
            message=templates[0] % ('Immersive Engineering', 'v0.8.146', 'v0.8.143', 'https://github.com/Max-Haswell/Immersive-Engineering/releases')
            self.assertIn('v0.8.146', message)
            self.assertIn('v0.8.143', message)
            if language=='ru_RU':
                self.assertEqual(message, 'Доступна новая версия Immersive Engineering: v0.8.146 (у вас v0.8.143). Скачать: https://github.com/Max-Haswell/Immersive-Engineering/releases')
            else:
                self.assertEqual(message, 'A new version of Immersive Engineering is available: v0.8.146 (installed v0.8.143). Download: https://github.com/Max-Haswell/Immersive-Engineering/releases')
            self.assertIn('https://github.com/Max-Haswell/Immersive-Engineering/releases', message)
        manual=(root / 'client/IEManualInstance.java').read_text()
        proxy=(root / 'client/ClientProxy.java').read_text()
        self.assertNotIn('ManualHelper.addEntry("updateNews_', proxy)
        self.assertIn('!category.equalsIgnoreCase(ManualHelper.CAT_UPDATE)', manual)
        self.assertIn('if(entry.getCategory().equalsIgnoreCase(ManualHelper.CAT_UPDATE))\n\t\t\treturn false;', manual)

    def test_contributor_registry_thread_safety(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        item = (root / 'common/items/ItemRevolver.java').read_text()
        downloader = (root / 'ImmersiveEngineering.java').read_text()
        botania = (root / 'common/util/compat/BotaniaHelper.java').read_text()
        self.assertIn('new ConcurrentHashMap<String, SpecialRevolver>()', item)
        self.assertIn('new HashMap<String, SpecialRevolver>(specialRevolversByTag).entrySet()', item)
        self.assertIn('synchronized(specialRevolvers)', item)
        self.assertIn('synchronized(ItemRevolver.specialRevolvers)', downloader)
        self.assertIn('synchronized(ItemRevolver.specialRevolvers)', botania)
        self.assertLess(downloader.index('activeThread = this;'), downloader.index('start();', downloader.index('activeThread = this;')))

    def test_contributor_list_is_bundled_and_offline(self):
        import json
        resource = ROOT / 'src/main/resources/assets/immersiveengineering/contributorRevolvers.json'
        self.assertEqual(resource.read_bytes(), (ROOT / 'contributorRevolvers.json').read_bytes())
        content = resource.read_text(encoding='utf-8')
        decoder = json.JSONDecoder()
        entries = []
        while content.strip():
            content = content.lstrip()
            entry, end = decoder.raw_decode(content)
            entries.append(entry)
            content = content[end:]
        self.assertTrue(entries)
        self.assertTrue(all(isinstance(e.get('uuid'), list) and 'baseUpgrades' in e for e in entries))
        self.assertIn('dev', [e.get('tag') for e in entries])
        code = (ROOT / 'src/main/java/blusunrize/immersiveengineering/ImmersiveEngineering.java').read_text()
        loader = code.split('public static class ThreadContributorSpecialsDownloader', 1)[1]
        self.assertIn('getResourceAsStream("/assets/immersiveengineering/contributorRevolvers.json")', loader)
        self.assertIn('StandardCharsets.UTF_8', loader)
        self.assertNotIn('openStream()', loader)
        self.assertNotIn('https://', loader)

    def test_machine_manual_entries(self):
        client = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/ClientProxy.java').read_text()
        for entry in ('autoWorkbench', 'mixer'):
            self.assertIn('ManualHelper.addEntry("' + entry + '"', client)
            for language in ('en_US', 'ru_RU'):
                text = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + language + '.lang')).read_text()
                for suffix in ('.name', '.subtext', '0', '1'):
                    self.assertIn('ie.manual.entry.' + entry + suffix + '=', text)

    def test_mixer_registration(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        content = (root / 'common/IEContent.java').read_text()
        client = (root / 'client/ClientProxy.java').read_text()
        common = (root / 'common/CommonProxy.java').read_text()
        for text in ('GameRegistry.registerBlock(blockMixer, blusunrize.immersiveengineering.common.blocks.metal.ItemBlockMultiblockPart.class, "mixerPart")', 'registerTile(blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer.class)', 'MultiblockMixer(blockMixer)'):
            self.assertIn(text, content)
        self.assertIn('new blusunrize.immersiveengineering.client.render.TileRenderMixer()', client)
        self.assertIn('((TileEntityMixer)te).canAccessContainer(player)', common)

    def test_mixer_tile_wiring(self):
        tile = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal/TileEntityMixer.java').read_text()
        for text in ('process.tick(tank, energy, inventory', 'worldObj.isRemote', 'worldObj.blockExists', 'Utils.writeInventory(inventory)', 'tank.writeToNBT', 'pos == ITEM_PORT', 'pos == ENERGY_PORT', 'pos != FLUID_INPUT', 'pos != FLUID_OUTPUT'):
            self.assertIn(text, tile)
        self.assertIn('if (!formed || offset == null || offset.length != 3', tile)
        self.assertIn('if (controller() != this || switchingRedstone || checkingMode || transferringFluid) return;', tile)
        self.assertIn('if (!hasIntactStructure() || energyExport || manualCharge.isActive() || potionTransfer.isActive()) { setVisualActive(false); return; }', tile)
        self.assertIn('!java.util.Arrays.equals(part.offset, shift)', tile)
        gui = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/gui/GuiMixer.java').read_text()
        container = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui/ContainerMixer.java').read_text()
        self.assertIn('textures/gui/mixer.png', gui)
        self.assertIn('tile.getFluidLayers()', gui)
        self.assertIn('tile.canAccessContainer(player)', container)
        self.assertIn('mergeItemStack(stack, 8, 44, true)', container)
        check = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks/MixerStructureCheck.java').read_text()
        for text in ('world.blockExists', 'Protection.cantBreak', 'Protection.cantInteract', 'player.canPlayerEdit', 'pipe.scaffoldCovering', 'pipe.sideConfig'):
            self.assertIn(text, check)
        self.assertNotIn('world.setBlock(', check)
        renderer = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderMixer.java').read_text()
        for text in ('mixer_mirrored.obj', 'mixer_agitator.obj', 'metal_multiblock_mixer.png'):
            self.assertIn(text, renderer)

    def test_mixer_completion_guard(self):
        root = ROOT / 'src/main/java'
        base = root / 'blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'common/blocks/metal/MixerCompletionGuard.java', base / 'common/blocks/metal/MixerRemainderResolver.java', base / 'common/util/inventory/MultiFluidTank.java', root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerCompletionGuardTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerCompletionGuardTest'], check=True)
        process = (base / 'common/blocks/metal/MixerProcess.java').read_text()
        self.assertIn('MixerCompletionGuard', process)

    def test_mixer_remainder_resolution(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'common/blocks/metal/MixerRemainderResolver.java', ROOT / 'tests/MixerRemainderResolverTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerRemainderResolverTest'], check=True)
        process = (base / 'common/blocks/metal/MixerProcess.java').read_text()
        self.assertIn('MixerRemainderResolver', process)

    def test_mixer_remainder_planning(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'common/blocks/metal/MixerRemainderPlan.java', ROOT / 'tests/MixerRemainderPlanTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerRemainderPlanTest'], check=True)
        recipe = (base / 'api/crafting/MixerRecipe.java').read_text()
        self.assertIn('!hasContainer(stack)', recipe)
        self.assertIn('ItemStack probe=stack.copy()', recipe)

    def test_mixer_client_particles(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        with tempfile.TemporaryDirectory() as output:
            sources = [base / 'common/blocks/metal/MixerParticleLogic.java', ROOT / 'tests/MixerParticleLogicTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerParticleLogicTest'], check=True)
        tile = (base / 'common/blocks/metal/TileEntityMixer.java').read_text()
        client = (base / 'client/ClientProxy.java').read_text()
        particle = (base / 'client/fx/EntityFXMixer.java').read_text()
        client_tick = tile[tile.index('if (worldObj.isRemote)'):tile.index('if (controller() != this || switchingRedstone || checkingMode || transferringFluid) return;')]
        self.assertIn('visual.isActive() && tank.getFluidAmount()>0 && worldObj.rand.nextInt(8)==0', client_tick)
        self.assertIn('FluidStack fluid=tank.getFluid()', client_tick)
        self.assertIn('ImmersiveEngineering.proxy.spawnMixerParticle', client_tick)
        self.assertIn('!world.isRemote', client)
        self.assertIn('gameSettings.particleSetting', client)
        self.assertIn('bubble ? 0 : 1', particle)
        self.assertIn('fluid.getFluid().getIcon(fluid)', particle)
        self.assertNotIn('world.setBlock', particle)

    def test_mixer_fluid_surfaces(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        with tempfile.TemporaryDirectory() as output:
            sources = [base / 'client/render/MixerFluidSurface.java', ROOT / 'tests/MixerFluidSurfaceTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerFluidSurfaceTest'], check=True)
        renderer = (base / 'client/render/TileRenderMixer.java').read_text()
        gui = (base / 'client/gui/GuiMixer.java').read_text()
        tile = (base / 'common/blocks/metal/TileEntityMixer.java').read_text()
        for text in ('if (mixer.formed) renderFluids(mixer)', 'fluid.getFluid().getIcon(fluid)', 'fluid.getFluid().getColor(fluid)',
                     'GL11.GL_DEPTH_BUFFER_BIT', 'GL11.glDepthMask(false)', 'MixerFluidSurface.layout(amounts,8000)'):
            self.assertIn(text, renderer)
        self.assertIn('for (int i = 0; i < layers.size(); i++)', gui)
        self.assertIn('if (execute && result > 0) m.syncTank()', tile)
        self.assertIn('result == MixerProcess.Result.COMPLETED) worldObj.markBlockForUpdate', tile)

    def test_mixer_agitator_animation(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        stubs.append(ROOT / 'tests/blueprint_nei_stubs/blusunrize/immersiveengineering/common/util/Utils.java')
        sources = [base / 'api/crafting/MixerRecipe.java', base / 'api/crafting/MixerIngredientAllocation.java',
                   base / 'common/blocks/metal/MixerProcess.java', *[base / ('common/blocks/metal/' + x + '.java') for x in ('MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan')], base / 'common/blocks/metal/MixerVisualState.java',
                   base / 'common/util/inventory/MultiFluidTank.java', ROOT / 'src/main/java/cofh/api/energy/IEnergyStorage.java',
                   ROOT / 'tests/MixerVisualStateTest.java', base / 'common/util/compat/haswellnexus/NexusStackMapping.java', base / 'common/util/compat/haswellnexus/NexusMixerSync.java', ROOT / 'tests/NexusMixerRealTest.java', base / 'api/crafting/ArcFurnaceRecipe.java', base / 'api/crafting/ArcAdditiveAllocation.java', base / 'common/util/compat/haswellnexus/NexusInputAlternatives.java', base / 'common/util/compat/haswellnexus/NexusArcSync.java', ROOT / 'tests/NexusArcRealTest.java', base / 'client/nei/ArcRecipeUsage.java', ROOT / 'tests/ArcRecipeUsageTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerVisualStateTest'], check=True)
            subprocess.run(['java', '-cp', output, 'NexusMixerRealTest'], check=True)
            subprocess.run(['java', '-cp', output, 'NexusArcRealTest'], check=True)
            subprocess.run(['java', '-cp', output, 'ArcRecipeUsageTest'], check=True)
        arc_nei=(base/'client/nei/NEIArcFurnaceHandler.java').read_text()
        self.assertIn('if(ArcRecipeUsage.matches(r,ingredient))',arc_nei)
        tile = (base / 'common/blocks/metal/TileEntityMixer.java').read_text()
        renderer = (base / 'client/render/TileRenderMixer.java').read_text()
        self.assertIn('if (descPacket) nbt.setBoolean("mixerVisualActive", visual.isActive())', tile)
        self.assertIn('if (descPacket) visual.setActive(nbt.getBoolean("mixerVisualActive"))', tile)
        self.assertIn('setVisualActive(MixerVisualState.processing(result))', tile)
        self.assertIn('if (visual.setActive(active)) worldObj.markBlockForUpdate', tile)
        self.assertIn('mixer.getAgitatorAngle(partialTicks)', renderer)
        self.assertIn('GL11.glTranslated(.5, 0, .5)', renderer)
        self.assertIn('GL11.glRotatef(angle, 0, 1, 0)', renderer)

    def test_multiblock_mixer_formation_adapter(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_formation_stubs').rglob('*.java'))
        sources = [base / name for name in ('MixerLayout.java', 'MixerFormationTransaction.java', 'MixerStructureCheck.java', 'MixerFormation.java', 'MultiblockMixer.java')]
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources] + [str(ROOT / 'tests/MultiblockMixerTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MultiblockMixerTest'], check=True)

    def test_mixer_block_lifecycle(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_block_stubs').rglob('*.java'))
        sources = [root / 'common/blocks/multiblocks/MixerLayout.java', root / 'common/blocks/metal/BlockMixer.java', ROOT / 'tests/MixerBlockTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerBlockTest'], check=True)
        container = (root / 'common/gui/ContainerMixer.java').read_text()
        self.assertIn('tile.canAccessContainer(player)', container)

    def test_mixer_energy_recovery(self):
        base = ROOT / 'src/main/java'
        with tempfile.TemporaryDirectory() as output:
            sources = [base / 'cofh/api/energy/IEnergyStorage.java', base / 'blusunrize/immersiveengineering/common/blocks/metal/MixerEnergyAccess.java', ROOT / 'tests/MixerEnergyAccessTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerEnergyAccessTest'], check=True)
        tile = (base / 'blusunrize/immersiveengineering/common/blocks/metal/TileEntityMixer.java').read_text()
        container = (base / 'blusunrize/immersiveengineering/common/gui/ContainerMixer.java').read_text()
        for text in ('!m.hasIntactStructure()', 'Protection.cantInteract', 'player.canPlayerEdit', 'master.worldObj.isRemote', 'energyExport = false;', 'process.readFromNBT', '|| energyExport || manualCharge.isActive() || potionTransfer.isActive()) { setVisualActive(false); return; }'):
            self.assertIn(text, tile)
        self.assertIn('player.openContainer != this', container)
        self.assertIn('tile.toggleEnergyExport(player)', container)

    def test_mixer_charge_item(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'cofh/api/energy/IEnergyStorage.java', root / 'cofh/api/energy/IEnergyContainerItem.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerChargeItem.java', ROOT / 'tests/MixerChargeItemTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerChargeItemTest'], check=True)
        tile = (root / 'blusunrize/immersiveengineering/common/blocks/metal/TileEntityMixer.java').read_text()
        self.assertIn('if (!canSwitchMode(player, 1, 0, 0)) return false;', tile)
        self.assertIn('if (m == null || !m.energyExport || m.potionTransfer.isActive()) return false;', tile)
        self.assertIn('m.manualCharge.charge(m.energy', tile)
        self.assertIn('controller()==m && m.energyExport && canSwitchMode(player,1,0,0)', tile)

    def test_guarded_manual_charge(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'cofh/api/energy/IEnergyStorage.java', root / 'cofh/api/energy/IEnergyContainerItem.java',
                   root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerChargeItem.java',
                   root / 'blusunrize/immersiveengineering/common/blocks/metal/GuardedManualCharge.java',
                   ROOT / 'tests/GuardedManualChargeTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GuardedManualChargeTest'], check=True)
        for filename in ('TileEntityMixer.java', 'TileEntityAutoWorkbench.java'):
            tile = (METAL / filename).read_text()
            self.assertIn('manualCharge.isActive()', tile)
            self.assertIn('m.manualCharge.charge(m.energy', tile)
            self.assertIn('player.inventory.setInventorySlotContents(slot,stack)', tile)

    def test_auto_workbench_registration(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        content = (root / 'common/IEContent.java').read_text()
        client = (root / 'client/ClientProxy.java').read_text()
        common = (root / 'common/CommonProxy.java').read_text()
        for value in ('GameRegistry.registerBlock(blockAutoWorkbench, blusunrize.immersiveengineering.common.blocks.metal.ItemBlockMultiblockPart.class, "autoWorkbenchPart")',
                      'registerTile(blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench.class)',
                      'MultiblockAutoWorkbench(blockAutoWorkbench)'):
            self.assertIn(value, content)
        self.assertIn('new blusunrize.immersiveengineering.client.render.TileRenderAutoWorkbench()', client)
        self.assertIn('((TileEntityAutoWorkbench)te).canAccessContainer(player)', common)

    def test_auto_workbench_renderer_assets(self):
        import importlib.util
        import struct
        source = ROOT / 'tools/prepare_autoworkbench_models.py'
        spec = importlib.util.spec_from_file_location('auto_model', source)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        models = ROOT / 'src/main/resources/assets/immersiveengineering/models/auto_workbench'
        for name in ('auto_workbench', 'auto_workbench_mirrored'):
            original = (models / (name + '.obj')).read_text()
            converted = (models / (name + '_legacy.obj')).read_text()
            self.assertEqual(converted, module.convert(original))
            for group in ('workbench', 'assembler', 'conveyor'):
                self.assertIn('o ' + group + '_quads\n', converted)
            groups = {}
            current = None
            for line in converted.splitlines():
                if line.startswith('o '):
                    current = line[2:]
                    groups[current] = set()
                elif line.startswith('f '):
                    groups[current].add(len(line.split()) - 1)
            self.assertTrue(all(len(sizes) == 1 for sizes in groups.values()))
            self.assertNotIn('usemtl ', converted)
            self.assertNotIn('mtllib ', converted)
            self.assertEqual(sum(line.startswith('f ') for line in original.splitlines()), sum(line.startswith('f ') for line in converted.splitlines()))
        texture = ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/auto_workbench_conveyor_static.png'
        self.assertEqual(struct.unpack('>II', texture.read_bytes()[16:24]), (16,16))
        renderer = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderAutoWorkbench.java').read_text()
        for group in ('workbench', 'assembler', 'conveyor'):
            self.assertIn('renderOnly("' + group + '_triangles","' + group + '_quads")', renderer)
        self.assertIn('workbench.pos!=TileEntityAutoWorkbench.MASTER', renderer)
        self.assertIn('finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }', renderer)

    def test_auto_workbench_block_lifecycle(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_block_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_formation_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_block_stubs').rglob('*.java'))
        sources = [root / 'common/blocks/multiblocks/MixerLayout.java', root / 'common/blocks/metal/BlockAutoWorkbench.java', ROOT / 'tests/AutoWorkbenchBlockTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchBlockTest'], check=True)
        common = (root / 'common/CommonProxy.java').read_text()
        client = (root / 'client/ClientProxy.java').read_text()
        self.assertIn('((TileEntityAutoWorkbench)te).canAccessContainer(player)', common)
        self.assertIn('new GuiAutoWorkbench', client.replace('new blusunrize.immersiveengineering.client.gui.GuiAutoWorkbench', 'new GuiAutoWorkbench'))

    def test_auto_workbench_formation_adapter(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_structure_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_formation_stubs').rglob('*.java'))
        extras = ROOT / 'tests/mixer_formation_stubs'
        stubs += list((extras / 'cpw').rglob('*.java')) + list((extras / 'net').rglob('*.java')) + [extras / 'blusunrize/immersiveengineering/api/MultiblockHandler.java']
        sources = [root / name for name in ('MixerLayout.java', 'MixerFormationTransaction.java', 'AutoWorkbenchLayout.java', 'AutoWorkbenchStructureCheck.java', 'AutoWorkbenchFormation.java', 'AutoWorkbenchDisassembly.java', 'MultiblockAutoWorkbench.java')]
        sources += [ROOT / 'tests/AutoWorkbenchFormationTest.java', ROOT / 'tests/MultiblockAutoWorkbenchTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MultiblockAutoWorkbenchTest'], check=True)

    def test_auto_workbench_item_output(self):
        stubs = list((ROOT / 'tests/cloche_stubs').rglob('*.java'))
        source = METAL / 'AutoWorkbenchItemOutput.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs] + [str(source), str(ROOT / 'tests/AutoWorkbenchItemOutputTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchItemOutputTest'], check=True)

    def test_auto_workbench_formation(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_structure_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_formation_stubs').rglob('*.java'))
        sources = [root / name for name in ('MixerLayout.java', 'MixerFormationTransaction.java', 'AutoWorkbenchLayout.java', 'AutoWorkbenchStructureCheck.java', 'AutoWorkbenchFormation.java', 'AutoWorkbenchDisassembly.java')]
        sources.append(ROOT / 'tests/AutoWorkbenchFormationTest.java')
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchFormationTest'], check=True)

    def test_auto_workbench_structure_preflight(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_structure_stubs').rglob('*.java'))
        sources = [root / name for name in ('MixerLayout.java', 'AutoWorkbenchLayout.java', 'AutoWorkbenchStructureCheck.java')]
        sources.append(ROOT / 'tests/AutoWorkbenchStructureCheckTest.java')
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchStructureCheckTest'], check=True)

    def test_auto_workbench_nei_blueprints(self):
        root=ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT / 'tests/blueprint_nei_stubs').rglob('*.java'))
        shared=ROOT / 'tests/cloche_nei_stubs'
        stubs += [shared / x for x in ('net/minecraft/item/ItemStack.java','net/minecraft/client/gui/inventory/GuiContainer.java','net/minecraft/util/StatCollector.java','net/minecraftforge/oredict/OreDictionary.java','org/lwjgl/opengl/GL11.java','codechicken/lib/gui/GuiDraw.java')]
        # The ore dictionary stub depends on Item and NBT helpers from the same fixture.
        stubs += [shared / 'net/minecraft/item/Item.java',shared / 'net/minecraft/creativetab/CreativeTabs.java']
        sources=[root / 'client/nei/NEIBlueprintHandler.java',root / 'client/nei/NEIAutoWorkbenchHandler.java',ROOT / 'tests/BlueprintNEITest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'BlueprintNEITest'],check=True)
        self.assertIn('registerDualHandler(new NEIAutoWorkbenchHandler())',(root / 'client/nei/NEIConfig.java').read_text())

    def test_auto_workbench_mock_world(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java')) + list((ROOT / 'tests/autoworkbench_stubs').rglob('*.java')) + list((ROOT / 'tests/auto_tile_stubs').rglob('*.java'))
        energy = root / 'cofh/api/energy'
        sources = [energy / name for name in ('IEnergyStorage.java', 'EnergyStorage.java', 'IEnergyConnection.java', 'IEnergyReceiver.java', 'IEnergyProvider.java', 'IEnergyHandler.java', 'IEnergyContainerItem.java')]
        sources += [root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/blocks/multiblocks/AutoWorkbenchLayout.java']
        sources += [root / ('blusunrize/immersiveengineering/common/blocks/metal/' + name) for name in ('AutoWorkbenchIngredientPlan.java', 'AutoWorkbenchCompletionGuard.java', 'AutoWorkbenchVisualState.java', 'MixerRemainderPlan.java', 'MixerRemainderResolver.java', 'AutoWorkbenchRemainderPlan.java', 'AutoWorkbenchRemainderResolver.java', 'AutoWorkbenchProcess.java', 'AutoWorkbenchRecipeSelection.java', 'MixerChargeItem.java', 'GuardedManualCharge.java', 'AutoWorkbenchItemOutput.java', 'TileEntityAutoWorkbench.java')]
        sources.append(ROOT / 'tests/AutoWorkbenchTileTest.java')
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchTileTest'], check=True)

    def test_auto_workbench_visual_timing(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchVisualState.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source), str(ROOT / 'tests/AutoWorkbenchVisualStateTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchVisualStateTest'], check=True)

    def test_auto_workbench_item_path(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        sources = [base / 'common/blocks/metal/AutoWorkbenchVisualState.java', base / 'client/render/AutoWorkbenchItemPath.java', ROOT / 'tests/AutoWorkbenchItemPathTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchItemPathTest'], check=True)

    def test_auto_workbench_animated_geometry(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location('prepare_autoworkbench_animation', ROOT / 'tools/prepare_autoworkbench_animation.py')
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        models = ROOT / 'src/main/resources/assets/immersiveengineering/models/auto_workbench'
        original = (models / 'auto_workbench_animated.obj').read_text()
        converted = (models / 'auto_workbench_animated_legacy.obj').read_text()
        self.assertEqual(module.convert(original), converted)
        self.assertEqual(sorted(line for line in original.splitlines() if line.startswith('f ')),
                         sorted(line for line in converted.splitlines() if line.startswith('f ')))
        self.assertEqual([line for line in original.splitlines() if line.startswith(('v ', 'vt ', 'vn '))],
                         [line for line in converted.splitlines() if line.startswith(('v ', 'vt ', 'vn '))])
        with self.assertRaises(ValueError): module.convert('o unexpected\nv 0 0 0\nf 1 1 1')
        with self.assertRaises(ValueError): module.convert('v 0 0 0\nf 1 1 1')
        with self.assertRaises(ValueError): module.convert('o lift\nv 0 0 0\nf 1 1 1 1 1')
        for group in ('lift', 'drill', 'press', 'pressLift', 'blueprint'):
            self.assertIn('o ' + group + '_quads', converted)
        render = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderAutoWorkbench.java').read_text()
        for group in ('lift', 'drill', 'press', 'pressLift', 'blueprint'):
            self.assertIn('renderOnly("' + group + '_quads")', render)
        self.assertIn('workbench.getVisualFrame(partialTicks)', render)
        self.assertIn('workbench.getVisualItems()', render)
        self.assertIn('RenderItem.renderInFrame=previous', render)
        self.assertIn('AutoWorkbenchItemPath.position(frame,workbench.mirrored,i,items.length)', render)
        self.assertIn('workbench.getVisualProduct()', render)
        self.assertIn('frame>180*.78f', render)
        self.assertIn('GL11.glScaled(-1,1,1)', render)
        self.assertIn('workbench.getStackInSlot(0)!=null', render)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/metal_multiblock_autoworkbench_blueprint.png').is_file())

    def test_auto_workbench_gui_mutation(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui'
        stubs = list((ROOT / 'tests/auto_gui_stubs').rglob('*.java'))
        sources = [root / 'ContainerAutoWorkbench.java', ROOT / 'tests/AutoWorkbenchContainerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchContainerTest'], check=True)

    def test_auto_workbench_gui_contract(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        container = (root / 'common/gui/ContainerAutoWorkbench.java').read_text()
        gui = (root / 'client/gui/GuiAutoWorkbench.java').read_text()
        for text in ('player.openContainer!=this', 'tile.cycleRecipe(player,-1,this)', 'tile.cycleRecipe(player,1,this)', 'tile.selectRecipe(player,-1,this)', 'new IESlot.Output'):
            self.assertIn(text, container)
        self.assertIn('sendEnchantPacket(inventorySlots.windowId,button.id)', gui)
        self.assertIn('tile.setClientRecipe(value-1)', container)
        self.assertIn('tile.canAccessContainer(player)', container)

    def test_auto_workbench_tile_contract(self):
        tile = (METAL / 'TileEntityAutoWorkbench.java').read_text()
        for text in ('!hasIntactStructure()', 'AutoWorkbenchRecipeSelection.tick(process,inventory[0],selectedRecipe',
                     'worldObj.isRemote', 'm.hasIntactStructure()', 'Protection.cantInteract',
                     'process.readFromNBT', 'process.writeToNBT()', 'pos==INPUT_PORT', 'pos==OUTPUT_PORT'):
            self.assertIn(text, tile)
        self.assertIn('getOriginalBlock() { return null; }', tile)

    def test_auto_workbench_recipe_selection(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java')) + list((ROOT / 'tests/autoworkbench_stubs').rglob('*.java'))
        sources = [root / 'cofh/api/energy/IEnergyStorage.java', root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchIngredientPlan.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchProcess.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchCompletionGuard.java', *[root / ('blusunrize/immersiveengineering/common/blocks/metal/' + name + '.java') for name in ('MixerRemainderPlan','MixerRemainderResolver','AutoWorkbenchRemainderPlan','AutoWorkbenchRemainderResolver')], root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchRecipeSelection.java', ROOT / 'tests/AutoWorkbenchRecipeSelectionTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchRecipeSelectionTest'], check=True)

    def test_auto_workbench_remainder_preflight(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'MixerRemainderPlan.java', base / 'AutoWorkbenchRemainderPlan.java', ROOT / 'tests/AutoWorkbenchRemainderPlanTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchRemainderPlanTest'], check=True)

    def test_auto_workbench_remainder_resolver(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / (name + '.java') for name in ('MixerRemainderResolver','MixerRemainderPlan','AutoWorkbenchRemainderResolver','AutoWorkbenchRemainderPlan')]
        sources.append(ROOT / 'tests/AutoWorkbenchRemainderResolverTest.java')
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchRemainderResolverTest'], check=True)

    def test_auto_workbench_completion_guard(self):
        base = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'cofh/api/energy/IEnergyStorage.java', base / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchCompletionGuard.java', ROOT / 'tests/AutoWorkbenchCompletionGuardTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchCompletionGuardTest'], check=True)

    def test_auto_workbench_process(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'cofh/api/energy/IEnergyStorage.java', root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchIngredientPlan.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchProcess.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchCompletionGuard.java', *[root / ('blusunrize/immersiveengineering/common/blocks/metal/' + name + '.java') for name in ('MixerRemainderPlan','MixerRemainderResolver','AutoWorkbenchRemainderPlan','AutoWorkbenchRemainderResolver')], ROOT / 'tests/AutoWorkbenchProcessTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchProcessTest'], check=True)

    def test_auto_workbench_foundation(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/AutoWorkbenchIngredientPlan.java', root / 'blusunrize/immersiveengineering/common/blocks/multiblocks/AutoWorkbenchLayout.java', ROOT / 'tests/AutoWorkbenchTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'AutoWorkbenchTest'], check=True)

    def test_mixer_active_fluid_output(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'blusunrize/immersiveengineering/common/util/inventory/MultiFluidTank.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerActiveFluidOutput.java', ROOT / 'tests/MixerActiveFluidOutputTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerActiveFluidOutputTest'], check=True)
        tile = (root / 'blusunrize/immersiveengineering/common/blocks/metal/TileEntityMixer.java').read_text()
        self.assertIn('owner.canInteract(null,tx,ty,tz', tile)
        self.assertIn('world.getTileEntity(tx,ty,tz)==target', tile)
        self.assertIn('m.transferringFluid', tile)
        self.assertIn('owner.readFromNBT(nbt.getCompoundTag("mixerOwner"))', tile)

    def test_mixer_fluid_output(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'blusunrize/immersiveengineering/common/util/inventory/MultiFluidTank.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerFluidOutput.java', ROOT / 'tests/MixerFluidOutputTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerFluidOutputTest'], check=True)
        tile = (root / 'blusunrize/immersiveengineering/common/blocks/metal/TileEntityMixer.java').read_text()
        self.assertIn('MixerFluidOutput.drain(m.tank, fluid, m.outputAllFluids, execute)', tile)
        self.assertIn('canSwitchMode(player,-1,-1,0,true)', tile)
        self.assertIn('nbt.setBoolean("outputAllFluids", outputAllFluids)', tile)

    def test_concrete_curing_rules(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/concrete/ConcreteCuring.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source), str(ROOT / 'tests/ConcreteCuringTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'ConcreteCuringTest'], check=True)

    def test_concrete_bucket_registration(self):
        content = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('"bucketBiodiesel", "bucketConcrete"', content)
        self.assertIn('stack.getItemDamage()%2==0 && stack.getItemDamage()!=8?new ItemStack(Items.glass_bottle): new ItemStack(Items.bucket)', content)
        self.assertIn('stack.getItemDamage()%2==0 && stack.getItemDamage()!=8?16:1', content)
        self.assertIn('IEConcrete && FluidContainerRegistry.fillFluidContainer(new FluidStack(fluidConcrete,1000), new ItemStack(Items.bucket)) == null', content)
        self.assertIn('!FluidContainerRegistry.registerFluidContainer(new FluidStack(fluidConcrete,1000), new ItemStack(itemFluidContainers,1,8), new ItemStack(Items.bucket))', content)
        self.assertIn('itemFluidContainers.setMetaHidden(8)', content)
        texture = ROOT / 'src/main/resources/assets/immersiveengineering/textures/items/fluidContainers_bucketConcrete.png'
        self.assertTrue(texture.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'))
        for lang in ('en_US', 'ru_RU'):
            self.assertIn('item.ImmersiveEngineering.fluidContainers.bucketConcrete.name=', (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text())

    def test_mixer_minetweaker_actions(self):
        root = ROOT / 'src/main/java'
        base = root / 'blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_mt_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/MixerRecipe.java', base / 'api/crafting/MixerIngredientAllocation.java', base / 'common/blocks/metal/MixerProcess.java', *[base / ('common/blocks/metal/' + x + '.java') for x in ('MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan')], base / 'common/util/inventory/MultiFluidTank.java', base / 'common/util/compat/minetweaker/Mixer.java', root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerMineTweakerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerMineTweakerTest'], check=True)
        self.assertIn('MineTweakerAPI.registerClass(Mixer.class)', (base / 'common/util/compat/minetweaker/MTHelper.java').read_text())

    def test_bottling_nei_potion_matching(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = [p for p in (ROOT / 'tests/mixer_stubs').rglob('*.java') if p.name not in ('FluidStack.java','ApiUtils.java')]
        stubs += list((ROOT / 'tests/potion_stubs').rglob('*.java'))
        sources = [root / 'client/nei/BottlingNEIMatches.java', root / 'client/nei/MixerPotionNEILookup.java', ROOT / 'tests/BottlingNEIMatchesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'BottlingNEIMatchesTest'], check=True)
        handler=(root / 'client/nei/NEIBottlingMachineHandler.java').read_text()
        self.assertIn('"item".equals(inputId)',handler)
        self.assertIn('"liquid".equals(inputId)',handler)
        self.assertIn('getOverlayIdentifier().equals(outputId)',handler)
        self.assertIn('BottlingNEIMatches.usage(r,ingredient,registered,potion)',handler)
        self.assertIn('FluidContainerNEILookup.fluid(ingredient)',handler)
        self.assertIn('BottlingNEIMatches.output(r,result)',handler)
        self.assertIn('drawRepeatedFluidStackIcon(r.fluid,',handler)
        self.assertNotIn('inputId ==',handler)

    def test_mixer_nei_potion_bottle_discovery(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = [p for p in (ROOT / 'tests/mixer_stubs').rglob('*.java') if p.name not in ('FluidStack.java','ApiUtils.java')]
        stubs += [p for p in (ROOT / 'tests/mixer_nei_stubs').rglob('*.java') if p.name not in ('StatCollector.java','MixerPotionNEILookup.java')]
        stubs += list((ROOT / 'tests/potion_stubs').rglob('*.java'))
        sources = [root / 'api/crafting/MixerRecipe.java', root / 'api/crafting/MixerIngredientAllocation.java', root / 'client/nei/MixerPotionNEILookup.java', root / 'client/nei/FluidContainerNEILookup.java', root / 'client/nei/NEIMixerHandler.java', ROOT / 'tests/MixerPotionNEITest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerPotionNEITest'], check=True)
        lookup = (root / 'client/nei/MixerPotionNEILookup.java').read_text()
        self.assertNotIn('registerFluidContainer', lookup)

    def test_mixer_nei_discovery(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_nei_stubs').rglob('*.java'))
        sources = [root / 'api/crafting/MixerRecipe.java', root / 'api/crafting/MixerIngredientAllocation.java', root / 'client/nei/FluidContainerNEILookup.java', root / 'client/nei/NEIMixerHandler.java', ROOT / 'tests/MixerNEITest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerNEITest'], check=True)
        self.assertIn('registerDualHandler(new NEIMixerHandler())', (root / 'client/nei/NEIConfig.java').read_text())

    def test_mixer_manual_potion_transfer(self):
        root = ROOT / 'src/main/java'
        base = root / 'blusunrize/immersiveengineering'
        stubs = [p for p in (ROOT / 'tests/mixer_stubs').rglob('*.java') if p.name not in ('FluidStack.java','ApiUtils.java')]
        stubs += list((ROOT / 'tests/potion_stubs').rglob('*.java'))
        stubs += list((ROOT / 'tests/mixer_manual_stubs').rglob('*.java'))
        sources = [base / 'common/blocks/metal/MixerManualPotionTransfer.java', base / 'common/blocks/metal/MixerRegisteredFluidContainer.java', base / 'common/blocks/metal/MixerDynamicFluidContainer.java', base / 'common/util/inventory/MultiFluidTank.java', ROOT / 'tests/MixerManualPotionTransferTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerManualPotionTransferTest'], check=True)
        tile = (base / 'common/blocks/metal/TileEntityMixer.java').read_text()
        container = (base / 'common/gui/ContainerMixer.java').read_text()
        self.assertIn('canSwitchMode(player,-1,0,-1)',tile)
        self.assertIn('m.process.isTicking()',tile)
        self.assertIn('m.potionTransfer.isActive()',tile)
        self.assertIn('player.openContainer != this',container)
        self.assertIn('button == 3) return tile.emptyHeldPotion(player)',container)
        self.assertIn('button == 4 && tile.fillHeldPotion(player)',container)
        self.assertIn('canSwitchMode(player,-1,-1,0)',tile)
        self.assertIn('potionTransfer.fillBottle',tile)

    def test_mixer_potion_recipe(self):
        root = ROOT / 'src/main/java'
        base = root / 'blusunrize/immersiveengineering'
        stubs = [p for p in (ROOT / 'tests/mixer_stubs').rglob('*.java') if p.name not in ('FluidStack.java','ApiUtils.java')] + list((ROOT / 'tests/potion_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/MixerRecipe.java', base / 'api/crafting/MixerIngredientAllocation.java', base / 'common/util/inventory/MultiFluidTank.java', root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerPotionRecipeTest.java']
        sources += [base / ('common/blocks/metal/' + x + '.java') for x in ('MixerProcess','MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan','MixerPotionRecipe','MixerPotionFluid')]
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerPotionRecipeTest'], check=True)
        # Second run uses independently modeled legacy metadata flags, not the
        # simplified fixture's invented 100/200/300 potion values.
        legacy = list((ROOT / 'tests/potion_legacy_stubs').rglob('*.java'))
        legacy_stubs = [p for p in stubs if not (p.name == 'PotionHelper.java' or p.name == 'ItemPotion.java')] + legacy
        legacy_sources = [p for p in sources if p.name != 'MixerPotionRecipeTest.java'] + [ROOT / 'tests/MixerPotionLegacyMetadataTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, legacy_stubs + legacy_sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerPotionLegacyMetadataTest'], check=True)
        content = (base / 'common/IEContent.java').read_text()
        self.assertIn('if (FluidRegistry.registerFluid(mixerPotion)) fluidMixerPotion=mixerPotion', content)
        self.assertIn('if (fluidMixerPotion!=null)', content)
        self.assertIn('new blusunrize.immersiveengineering.common.blocks.metal.MixerPotionFluid', content)
        gui = (base / 'client/gui/GuiMixer.java').read_text()
        nei = (base / 'client/nei/NEIMixerHandler.java').read_text()
        self.assertIn('drawRepeatedFluidStackIcon(fluid,', gui)
        self.assertIn('drawRepeatedFluidStackIcon(in,', nei)
        self.assertIn('drawRepeatedFluidStackIcon(out,', nei)
        for name in ('potion_still.png','potion_flow.png'):
            self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/fluid' / name).is_file())

    def test_mixer_concrete_recipe(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'blusunrize/immersiveengineering/api/crafting/MixerRecipe.java', root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/util/inventory/MultiFluidTank.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerProcess.java', *[root / ('blusunrize/immersiveengineering/common/blocks/metal/' + x + '.java') for x in ('MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan')], root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerConcreteRecipe.java', root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerConcreteRecipeTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerConcreteRecipeTest'], check=True)
        content = (root / 'blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('MixerConcreteRecipe.register(', content)
        self.assertIn('FluidRegistry.getFluid("concrete")', content)
        client = (root / 'blusunrize/immersiveengineering/client/ClientEventHandler.java').read_text()
        self.assertIn('if(IEContent.IEConcrete)', client)
        for name in ('concrete_still.png', 'concrete_flow.png'):
            self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/fluid' / name).is_file())

    def test_mixer_container_redstone_control(self):
        stubs=list((ROOT / 'tests/auto_gui_stubs').rglob('*.java'))+list((ROOT / 'tests/mixer_gui_stubs').rglob('*.java'))
        sources=[ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui/ContainerMixer.java', ROOT / 'tests/MixerContainerRedstoneTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'MixerContainerRedstoneTest'],check=True)

    def test_mixer_tile_redstone_control(self):
        root = ROOT / 'src/main/java'
        stubs = [p for p in (ROOT / 'tests/mixer_stubs').rglob('*.java') if '/fluids/' not in str(p) and '/blusunrize/' not in str(p)]
        stubs += [p for p in (ROOT / 'tests/auto_tile_stubs').rglob('*.java') if p.name != 'World.java']
        stubs += list((ROOT / 'tests/mixer_tile_stubs').rglob('*.java'))
        sources = [root / ('cofh/api/energy/'+name+'.java') for name in ('EnergyStorage','IEnergyStorage','IEnergyConnection','IEnergyReceiver','IEnergyProvider','IEnergyHandler')]
        sources += [root / 'blusunrize/immersiveengineering/common/blocks/multiblocks/MixerLayout.java']
        sources += [METAL / (name+'.java') for name in ('TileEntityMixer','MixerVisualState','MixerParticleLogic','MixerEnergyAccess')]
        sources += [ROOT / 'tests/MixerTileRedstoneTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'MixerTileRedstoneTest'],check=True)

    def test_mixer_container_processing(self):
        root = ROOT / 'src/main/java'
        base = root / 'blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/MixerRecipe.java', base / 'api/crafting/MixerIngredientAllocation.java', base / 'common/util/inventory/MultiFluidTank.java', root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerContainerProcessTest.java']
        sources += [base / ('common/blocks/metal/' + x + '.java') for x in ('MixerProcess','MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan')]
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'MixerContainerProcessTest'], check=True)

    def test_mixer_processing(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        sources = [root / 'blusunrize/immersiveengineering/api/crafting/MixerRecipe.java', root / 'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java', root / 'blusunrize/immersiveengineering/common/util/inventory/MultiFluidTank.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerProcess.java', *[root / ('blusunrize/immersiveengineering/common/blocks/metal/' + x + '.java') for x in ('MixerCompletionGuard','MixerRemainderResolver','MixerRemainderPlan')], root / 'cofh/api/energy/IEnergyStorage.java', ROOT / 'tests/MixerProcessTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'MixerProcessTest'], check=True)

    def test_mixer_world_transactions(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java'))
        sources = [base / name for name in ('MixerLayout.java', 'MixerFormationTransaction.java', 'MixerStructureCheck.java', 'MixerFormation.java', 'MixerDisassembly.java')]
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources] + [str(ROOT / 'tests/MixerWorldTransactionTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MixerWorldTransactionTest'], check=True)

    def test_mixer_formation_transaction(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'MixerFormationTransaction.java'), str(ROOT / 'tests/MixerFormationTransactionTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MixerFormationTransactionTest'], check=True)
        formation = (base / 'MixerFormation.java').read_text()
        self.assertIn('MixerStructureCheck.canForm', formation)
        self.assertIn('world.restoringBlockSnapshots = true', formation)
        self.assertIn('restored.readFromNBT(cell.tileData)', formation)
        self.assertIn('tile.formed = true', formation)
        dismantle = (base / 'MixerDisassembly.java').read_text()
        for text in ('selected.isEmptyForDismantling()', 'Protection.cantBreak', 'Protection.cantInteract', 'Arrays.equals(part.offset, cell.offset)', 'restored.readFromNBT(cell.tileData)', 'world.blockExists'):
            self.assertIn(text, dismantle)

    def test_mixer_layout_and_assets(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/multiblocks'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'MixerLayout.java'), str(ROOT / 'tests/MixerLayoutTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MixerLayoutTest'], check=True)
        assets = ROOT / 'src/main/resources/assets/immersiveengineering'
        for name in ('mixer.obj', 'mixer_mirrored.obj', 'mixer_agitator.obj', 'mixer.mtl'):
            self.assertTrue((assets / 'models/mixer' / name).is_file())
        for name in ('blocks/metal_multiblock_mixer.png', 'gui/mixer.png'):
            self.assertTrue((assets / 'textures' / name).read_bytes().startswith(b'\x89PNG'))

    def test_mixer_multi_fluid_tank(self):
        tank = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/inventory/MultiFluidTank.java'
        stubs = list((ROOT / 'tests/mixer_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs] + [str(tank), str(ROOT / 'tests/MultiFluidTankTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MultiFluidTankTest'], check=True)

    def test_mixer_ingredient_allocation(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/api/crafting'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'MixerIngredientAllocation.java'), str(ROOT / 'tests/MixerIngredientAllocationTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'MixerIngredientAllocationTest'], check=True)
        recipe = (base / 'MixerRecipe.java').read_text()
        self.assertIn('fluid.containsFluid(input)', recipe)
        self.assertIn('MixerIngredientAllocation.allocate(amounts,available,matches)', recipe)
        self.assertIn('return output.copy()', recipe)

    def test_shield_magnet_selection_and_guards(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'common/items/ShieldMagnetRules.java'), str(ROOT / 'tests/ShieldMagnetRulesTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'ShieldMagnetRulesTest'], check=True)
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'common/items/ShieldUseTracker.java'), str(ROOT / 'tests/ShieldUseTrackerTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'ShieldUseTrackerTest'], check=True)
        magnet_stubs=list((ROOT / 'tests/shield_magnet_stubs').rglob('*.java'))
        magnet_sources=[base / 'common/items/ShieldMagnetRules.java', base / 'common/util/network/ShieldMagnetHandler.java', ROOT / 'tests/ShieldMagnetHandlerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in magnet_stubs+magnet_sources], check=True)
            subprocess.run(['java', '-cp', output, 'ShieldMagnetHandlerTest'], check=True)
        handler = (base / 'common/util/network/ShieldMagnetHandler.java').read_text()
        packet = (base / 'common/util/network/MessageShieldMagnet.java').read_text()
        self.assertIn('event.side != Side.SERVER || event.phase != TickEvent.Phase.END', handler)
        self.assertIn('player.openContainer != player.inventoryContainer', handler)
        self.assertIn('player.inventory.getItemStack() != null', handler)
        self.assertIn('player.isUsingItem()', handler)
        self.assertNotIn('getItemInUseCount()', handler)
        self.assertNotIn('getItemInUse()', handler)
        shield = (base / 'common/items/ItemEngineersShield.java').read_text()
        self.assertNotIn('getItemInUseCount()', shield)
        self.assertNotIn('getItemInUse()', shield)
        self.assertIn('shieldUse.ready(player, held, player.worldObj, player.worldObj.getTotalWorldTime(), USE_DURATION, 5)', shield)
        self.assertIn('shieldUse.record(player, stack, player.worldObj, player.worldObj.getTotalWorldTime(), count)', shield)
        self.assertIn('org.lwjgl.input.Keyboard.KEY_NONE', (base / 'client/ClientProxy.java').read_text())
        self.assertIn('ShieldMagnetRules.destination', handler)
        # A manually moved shield may still carry a return slot from an earlier swap.
        self.assertIn('candidates[i] = isMagnetic(candidate);', handler)
        self.assertIn('shield.getTagCompound().setInteger(RETURN_SLOT, other)', handler)
        self.assertNotIn('readInt', packet)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/items/toolupgrade_shieldMagnet.png').is_file())

    def test_shield_shaders(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        shield = (base / 'common/items/ItemEngineersShield.java').read_text()
        registry = (base / 'api/shader/ShaderRegistry.java').read_text()
        renderer = (base / 'client/render/ItemRenderEngineersShield.java').read_text()
        self.assertIn('getInternalSlots(ItemStack stack) { return 3; }', shield)
        self.assertIn('new IESlot.Shader(container, inventory, 2', shield)
        self.assertIn('new ShaderCaseShield(overlayType, colourPrimary, colourSecondary, additionalTexture)', registry)
        self.assertIn('ClientUtils.tessellateWavefrontGroupObjectWithIconUVs', renderer)
        textures = ROOT / 'src/main/resources/assets/immersiveengineering/textures/items/shaders'
        for name in ['shield_0', 'shield_uncoloured', 'shield_circuit', 'shield_pipes', 'shield_shark', 'shield_fusion', 'shield_sponsor'] + ['shield_1_' + str(i) for i in range(9)]:
            self.assertTrue((textures / (name + '.png')).read_bytes().startswith(b'\x89PNG'))

    def test_shield_modules_and_protection(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        shield = (base / 'common/items/ItemEngineersShield.java').read_text()
        upgrade = (base / 'common/items/ItemToolUpgrade.java').read_text()
        self.assertIn('extends ItemUpgradeableTool implements IEnergyContainerItem, IShaderEquipableItem', shield)
        self.assertIn('!Protection.cantDamage(player, target)', shield)
        self.assertIn('!(target instanceof EntityPlayer)', shield)
        self.assertIn('cooldown(stack, "shieldShockCooldown")', shield)
        self.assertIn('new EntityDamageSource("flux", player)', shield)
        self.assertIn('extractEnergy(stack, 20, true)', shield)
        self.assertIn('"shieldFlash","shieldShock","shieldMagnet"', upgrade)
        for texture in ('toolupgrade_shieldFlash.png', 'toolupgrade_shieldShock.png', 'engineersShield.png'):
            self.assertTrue((ROOT / ('src/main/resources/assets/immersiveengineering/textures/items/' + texture)).read_bytes().startswith(b'\x89PNG'))

    def test_engineers_shield(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'common/items/ShieldBlockRules.java'), str(ROOT / 'tests/ShieldBlockRulesTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'ShieldBlockRulesTest'], check=True)
        shield = (base / 'common/items/ItemEngineersShield.java').read_text()
        self.assertIn('event.source.isUnblockable()', shield)
        self.assertIn('!player.isUsingItem()', shield)
        self.assertIn('shieldUse.ready(player, held, player.worldObj, player.worldObj.getTotalWorldTime(), USE_DURATION, 5)', shield)
        self.assertIn('!ShieldBlockRules.facesAttack', shield)
        self.assertIn('held.damageItem(wear, player)', shield)
        content = (base / 'common/IEContent.java').read_text()
        self.assertIn('MinecraftForge.EVENT_BUS.register(blusunrize.immersiveengineering.common.items.ItemEngineersShield.instance)', content)
        assets = ROOT / 'src/main/resources/assets/immersiveengineering'
        self.assertIn('o shield', (assets / 'models/shield_legacy.obj').read_text())
        self.assertTrue((assets / 'textures/items/shield.png').read_bytes().startswith(b'\x89PNG'))
        for lang in ('en_US', 'ru_RU'):
            self.assertIn('item.ImmersiveEngineering.engineersShield.name=', (assets / ('lang/' + lang + '.lang')).read_text())

    def test_tesla_block_prototype(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_block_stubs').rglob('*.java')) + list((ROOT / 'tests/tesla_block_stubs').rglob('*.java'))
        sources = [ROOT / 'src/main/java/cofh/api/energy/IEnergyContainerItem.java', root / 'common/blocks/multiblocks/MixerLayout.java', root / 'common/blocks/metal/PrototypeMachineOperationGuard.java', METAL/'TwoBlockTransactionGuard.java', METAL/'TwoBlockPlacementTransaction.java', METAL/'TwoBlockWorldWriteGuard.java', METAL/'TwoBlockMasterFactoryCapture.java', root / 'common/blocks/metal/BlockTeslaCoil.java', root / 'common/blocks/metal/ItemBlockTeslaCoil.java', ROOT / 'tests/TeslaCoilBlockTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilBlockTest'], check=True)
        item = (root / 'common/blocks/metal/ItemBlockTeslaCoil.java').read_text()
        self.assertIn('TwoBlockTeslaItemPlacement.place', item)
        bridge=(METAL/'TwoBlockTeslaItemPlacement.java').read_text()
        self.assertIn('TwoBlockForgePlacementEvent.capture', bridge)
        self.assertIn('attempt.commitOwner()', bridge)
        self.assertIn('world.captureBlockSnapshots=capture', bridge)

    def test_tesla_prototype_model(self):
        import importlib.util
        tool = ROOT / 'tools/prepare_tesla_prototype_model.py'
        spec = importlib.util.spec_from_file_location('tesla_prototype_model', tool)
        module = importlib.util.module_from_spec(spec); spec.loader.exec_module(module)
        models = ROOT / 'src/main/resources/assets/immersiveengineering/models/tesla_coil'
        result = module.convert((models / 'teslacoil_upstream.obj').read_text())
        self.assertEqual(result, (models / 'teslacoil_prototype.obj').read_text())
        original = (models / 'teslacoil_upstream.obj').read_text()
        full = module.convert(original, full_size=True)
        self.assertEqual(full, (models / 'teslacoil_fullsize.obj').read_text())
        def records(text, kind): return [line for line in text.splitlines() if line.startswith(kind+' ')]
        source_vertices=[list(map(float,line.split()[1:])) for line in records(original,'v')]
        full_vertices=[list(map(float,line.split()[1:])) for line in records(full,'v')]
        self.assertEqual(len(source_vertices),len(full_vertices))
        for (x,y,z), (fx,fy,fz) in zip(source_vertices,full_vertices):
            self.assertAlmostEqual(fx,x,places=6);self.assertAlmostEqual(fy,1-z,places=6);self.assertAlmostEqual(fz,y,places=6)
        self.assertEqual(records(original,'vt'),records(full,'vt'))
        self.assertEqual(records(original,'f'),records(full,'f'))
        self.assertAlmostEqual(max(v[1] for v in full_vertices),1.875)
        vertices = [list(map(float, line.split()[1:])) for line in result.splitlines() if line.startswith('v ')]
        self.assertEqual(len(vertices), 112)
        for v in vertices:
            self.assertTrue(all(0 <= axis <= 1 for axis in v))
        self.assertEqual(sum(line.startswith('f ') for line in result.splitlines()), 76)
        self.assertIn('o coil', result)
        proxy = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/ClientProxy.java').read_text()
        self.assertIn('new blusunrize.immersiveengineering.client.render.TileRenderTeslaPrototype()', proxy)
        self.assertIn('new blusunrize.immersiveengineering.client.render.ItemRenderTeslaPrototype()', proxy)

    def test_tesla_prototype_registration(self):
        content = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('ItemBlockTeslaCoil.class, "teslaCoilPrototype"', content)
        self.assertIn('registerTile(blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil.class)', content)
        self.assertIn('new blusunrize.immersiveengineering.common.blocks.metal.BlockTeslaCoil().setCreativeTab', content)
        for lang in ('en_US', 'ru_RU'):
            self.assertIn('tile.ImmersiveEngineering.teslaCoilPrototype.name=', (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text())

    def test_tesla_coil_prototype(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/tesla_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_stubs/net/minecraft/nbt').glob('*.java')) + list((ROOT / 'tests/mixer_stubs/net/minecraft/item').glob('*.java')) + list((ROOT / 'tests/mixer_stubs/net/minecraft/block').glob('*.java'))
        sources = [root / ('cofh/api/energy/' + name) for name in ('IEnergyStorage.java', 'EnergyStorage.java', 'IEnergyConnection.java', 'IEnergyReceiver.java', 'IEnergyProvider.java', 'IEnergyHandler.java', 'IEnergyContainerItem.java')]
        sources += [root / 'blusunrize/immersiveengineering/common/blocks/metal/MixerChargeItem.java', METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', root / 'blusunrize/immersiveengineering/common/blocks/metal/TileEntityTeslaCoil.java', ROOT / 'tests/TwoBlockMasterDummyIntegrationTest.java', ROOT / 'tests/TwoBlockMasterLinkTest.java', ROOT / 'tests/TeslaCoilPrototypeTest.java', ROOT / 'tests/TeslaCoilModesTest.java', ROOT / 'tests/TeslaCoilCombatTest.java', ROOT / 'tests/TeslaCoilConfigTest.java', ROOT / 'tests/TeslaCoilPairPowerTest.java', ROOT / 'tests/TeslaArcRenderBoundsTest.java', ROOT / 'tests/TeslaPairManagementTest.java', ROOT / 'tests/TwoBlockTeslaOwnerTest.java', ROOT / 'tests/TwoBlockTeslaSoundTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockMasterDummyIntegrationTest', 'tesla'], check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockMasterLinkTest', 'tesla'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilPrototypeTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilModesTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilCombatTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilConfigTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaCoilPairPowerTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaArcRenderBoundsTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaPairManagementTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockTeslaOwnerTest'], check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockTeslaSoundTest'], check=True)
        sounds=json.loads((ROOT / 'src/main/resources/assets/immersiveengineering/sounds.json').read_text())
        self.assertEqual(sounds['tesla']['sounds'], ['tesla'])
        self.assertEqual(hashlib.sha256((ROOT / 'src/main/resources/assets/immersiveengineering/sounds/tesla.ogg').read_bytes()).hexdigest(), '279d776ec26d689c6d43553e4f70bf843856e9750c420ab5644016753d951995')
        render = (root / 'blusunrize/immersiveengineering/client/render/TileRenderTeslaPrototype.java').read_text()
        self.assertIn('GL11.GL_LINE_BIT', render)
        self.assertIn('renderArc((TileEntityTeslaCoil)tile,layout)', render)
        self.assertIn('TeslaPairView.layout(tile)', render)
        self.assertIn('teslacoil_fullsize.obj', render)
        self.assertIn('pointsFrom(origin[0],origin[1],origin[2]', render)
        proxy=(root / 'blusunrize/immersiveengineering/client/ClientProxy.java').read_text()
        self.assertIn('registerBlockHandler(new blusunrize.immersiveengineering.client.render.BlockRenderTwoBlockMachineDummy())', proxy)
        dummy_renderer=(root / 'blusunrize/immersiveengineering/client/render/BlockRenderTwoBlockMachineDummy.java').read_text()
        self.assertIn('TeslaPairView.layout(tile)!=null', dummy_renderer)
        self.assertIn('renderer.renderStandardBlock', dummy_renderer)
        for lang in ('en_US', 'ru_RU'):
            translations = (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text()
            for key in ('helpPulse', 'helpHostile', 'helpRecovery', 'helpSpace', 'helpDirection', 'helpDismantle'):
                self.assertIn('desc.ImmersiveEngineering.teslaPrototype.' + key + '=', translations)
        protection = (root / 'com/gamerforea/immersiveengineering/Protection.java').read_text()
        self.assertIn('backend.canDamage(target)', protection)
        self.assertIn('!fake.cantDamage(target)', protection)

    def test_tesla_arc_geometry(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TeslaArcGeometry.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source), str(ROOT / 'tests/TeslaArcGeometryTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'TeslaArcGeometryTest'], check=True)

    def test_fluorescent_tube_tesla_pulse(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/mixer_stubs/net/minecraft/nbt').glob('*.java'))
        sources = [root / 'cofh/api/energy/IEnergyStorage.java', root / 'cofh/api/energy/EnergyStorage.java',
                   root / 'blusunrize/immersiveengineering/common/entities/FluorescentTubeCharge.java', ROOT / 'tests/FluorescentTubeChargeTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + sources], check=True)
            subprocess.run(['java', '-cp', output, 'FluorescentTubeChargeTest'], check=True)
        entity = (root / 'blusunrize/immersiveengineering/common/entities/EntityFluorescentTube.java').read_text()
        for value in ('implements ITeslaEntity', 'worldObj.isRemote', 'source.getWorldObj()!=worldObj',
                      'worldObj.getTileEntity(source.xCoord,source.yCoord,source.zCoord)!=source', 'charge.pulse(',
                      'dataWatcher.updateObject(ACTIVE, Byte.valueOf((byte)1))', 'charge.clear()'):
            self.assertIn(value, entity)
        model = (root / 'blusunrize/immersiveengineering/client/render/FluorescentTubeModel.java').read_text()
        self.assertIn('if(active) GL11.glDisable(GL11.GL_LIGHTING)', model)
        self.assertIn('float brightness=active ? 1f : .3f;', model)

    def test_fluorescent_tube_color_controls(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(base / 'common/items/FluorescentTubeColor.java'), str(ROOT / 'tests/FluorescentTubeColorTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'FluorescentTubeColorTest'], check=True)
        container = (base / 'common/gui/ContainerModWorkbench.java').read_text()
        self.assertIn('player.openContainer != this || !canInteractWith(player)', container)
        self.assertIn('tile.markDirty()', container)
        self.assertIn('detectAndSendChanges()', container)

    def test_fluorescent_tube_placement(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/ItemFluorescentTube.java'
        stubs = list((ROOT / 'tests/tube_placement_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in stubs + [source, ROOT / 'tests/FluorescentTubePlacementTest.java']], check=True)
            subprocess.run(['java', '-cp', output, 'FluorescentTubePlacementTest'], check=True)

    def test_fluorescent_tube_entity_callbacks(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/tube_entity_stubs').rglob('*.java'))
        sources = stubs + [base / 'common/entities/EntityFluorescentTube.java',
                  base / 'common/entities/FluorescentTubeCharge.java', base / 'api/tool/ITeslaEntity.java',
                  ROOT / 'tests/FluorescentTubeEntityTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'FluorescentTubeEntityTest'], check=True)

    def test_fluorescent_tube_registration_and_resources(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        content = (base / 'common/IEContent.java').read_text()
        item = (base / 'common/items/ItemFluorescentTube.java').read_text()
        entity = (base / 'common/entities/EntityFluorescentTube.java').read_text()
        model = (ROOT / 'src/main/resources/assets/immersiveengineering/models/fluorescent_tube.obj').read_text()
        self.assertIn('ItemFluorescentTube.register()', content)
        self.assertIn('EntityFluorescentTube.class, "fluorescentTube", 7', content)
        self.assertIn('Protection.cantInteract', item)
        self.assertIn('Protection.cantDamage', entity)
        self.assertIn('getCollidingBoundingBoxes', item)
        self.assertIn('o ends', model)
        self.assertIn('o tube', model)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/items/fluorescentTube.png').read_bytes().startswith(b'\x89PNG'))
        for lang in ('en_US', 'ru_RU'):
            self.assertIn('item.ImmersiveEngineering.fluorescentTube.name=', (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text())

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

    def test_powerpack_charge_transaction(self):
        stubs = ROOT / 'tests/mixer_stubs/net/minecraft'
        root = ROOT / 'src/main/java'
        sources = [stubs / 'item/Item.java', stubs / 'item/ItemStack.java', stubs / 'block/Block.java',
                   stubs / 'nbt/NBTBase.java', stubs / 'nbt/NBTTagCompound.java', stubs / 'nbt/NBTTagList.java',
                   root / 'cofh/api/energy/IEnergyContainerItem.java',
                   root / 'blusunrize/immersiveengineering/common/items/PowerpackCharge.java', ROOT / 'tests/PowerpackChargeTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'PowerpackChargeTest'], check=True)
        source = (root / 'blusunrize/immersiveengineering/common/items/ItemPowerpack.java').read_text()
        for part in ('if (charging ||', 'charging = true', 'finally { charging = false; }',
                     'player.getEquipmentInSlot(3)==pack', 'ItemStack.areItemStacksEqual(pack,expectedPack[0])',
                     'setEnergy(pack,energy-amount)', 'PowerpackCharge.transfer'):
            self.assertIn(part, source)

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

    def test_earmuffs_dye_recipe(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/earmuff_dye_stubs').rglob('*.java'))
        sources=[base/'common/items/EarmuffColour.java',base/'common/crafting/RecipeEarmuffColour.java',ROOT/'tests/EarmuffColourTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'EarmuffColourTest'],check=True)
        self.assertIn('GameRegistry.addRecipe(new RecipeEarmuffColour())',(base/'common/IERecipes.java').read_text())
        self.assertIn('EarmuffColour.get(stack)',(base/'common/items/ItemEarmuffs.java').read_text())
        self.assertIn('GL11.glPopAttrib()', (base/'client/models/ModelEarmuffs.java').read_text())

    def test_earmuffs_colour_model(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/earmuff_model_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'client/models/ModelEarmuffs.java',ROOT/'tests/ModelEarmuffColourTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'ModelEarmuffColourTest'],check=True)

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

    def test_bottling_container_copy(self):
        stubs = ROOT / 'tests/mixer_stubs/net/minecraft'
        sources = [stubs / 'item/Item.java', stubs / 'item/ItemStack.java', stubs / 'block/Block.java',
                   stubs / 'nbt/NBTBase.java', stubs / 'nbt/NBTTagCompound.java', stubs / 'nbt/NBTTagList.java', ROOT / 'tests/mixer_stubs/net/minecraftforge/fluids/FluidStack.java',
                   ROOT / 'tests/bottling_stubs/net/minecraftforge/fluids/IFluidContainerItem.java',
                   METAL / 'BottlingContainerFill.java', ROOT / 'tests/BottlingContainerFillTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'BottlingContainerFillTest'], check=True)
        tile = (METAL / 'TileEntityBottlingMachine.java').read_text()
        self.assertIn('filled != null && fs != null && fs.amount > 0', tile)
        self.assertIn('BottlingContainerFill.prepare(empty, this.tank.getFluid())', tile)
        self.assertIn('fs.isFluidEqual(this.tank.getFluid())', tile)
        self.assertIn('this.tank==originalTank', tile)
        self.assertIn('if (committed != null) this.inventory[i] = committed.copy()', tile)

    def test_chemthrower_shot(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/entities'
        stubs = list((ROOT / 'tests/chem_shot_stubs').rglob('*.java'))
        sources = [root / 'ChemthrowerImpactGuard.java', root / 'EntityChemthrowerShot.java', METAL / 'MixerPotionSpray.java', ROOT / 'tests/ChemthrowerShotTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'ChemthrowerShotTest'], check=True)

    def test_chemthrower_impact_guard(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/entities'
        stubs = list((ROOT / 'tests/chem_guard_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + [root / 'ChemthrowerImpactGuard.java', ROOT / 'tests/ChemthrowerImpactGuardTest.java'])), check=True)
            subprocess.run(['java', '-cp', output, 'ChemthrowerImpactGuardTest'], check=True)
        shot = (root / 'EntityChemthrowerShot.java').read_text()
        for value in ('ChemthrowerImpactGuard.canImpactBlock(impactWorld,mop,this.fake', 'this.getShooter() instanceof EntityPlayer', 'nbt.setString("ieFluid", this.fluid.getName())', 'FluidRegistry.getFluid(nbt.getString("ieFluid"))'):
            self.assertIn(value, shot)

    def test_enderio_compat_recipes(self):
        compat=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/thermal_chem_stubs').rglob('*.java'))+list((ROOT/'tests/enderio_compat_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[compat/'EnderIOHelper.java',compat/'LegacyModChemthrowerEffects.java',ROOT/'tests/EnderIOCompatTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'EnderIOCompatTest'],check=True)

    def test_legacy_mod_chemthrower_effects(self):
        compat=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat'
        stubs=list((ROOT/'tests/thermal_chem_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[compat/'LegacyModChemthrowerEffects.java',ROOT/'tests/LegacyModChemthrowerEffectsTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'LegacyModChemthrowerEffectsTest'],check=True)
        self.assertIn('LegacyModChemthrowerEffects.forestry()', (compat/'ForestryHelper.java').read_text())
        self.assertIn('LegacyModChemthrowerEffects.enderIO()', (compat/'EnderIOHelper.java').read_text())
        self.assertIn('LegacyModChemthrowerEffects.tConstruct()', (compat/'TConstructHelper.java').read_text())

    def test_metal_press_nei_input_copies(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=[ROOT/'tests/sponge_stubs/net/minecraft/item/ItemStack.java',ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'client/nei/MetalPressNEIInputs.java',ROOT/'tests/MetalPressNEIInputsTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'MetalPressNEIInputsTest'],check=True)
        handler=(base/'client/nei/NEIMetalPressHandler.java').read_text()
        self.assertIn('MetalPressNEIInputs.copy(recipe.input, recipe.inputSize)',handler)
        self.assertIn('if(displayable(r)',handler)
        self.assertIn('if(arecipes.isEmpty())return;',handler)

    def test_tconstruct_projectile_registration(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=[p for p in (ROOT/'tests/railgun_stubs').rglob('*.java') if p.name!='ComparableItemStack.java']
        stubs+=list((ROOT/'tests/tconstruct_projectile_stubs').rglob('*.java'))
        sources=[base/'api/tool/RailgunHandler.java',base/'common/util/compat/TConstructProjectiles.java',ROOT/'tests/TConstructProjectilesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'TConstructProjectilesTest'],check=True)
        self.assertEqual((base/'common/util/compat/TConstructHelper.java').read_text().count('TConstructProjectiles.register();'),2)

    def test_railcraft_projectile_registration(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/railgun_stubs').rglob('*.java'))
        sources=[base/'api/tool/RailgunHandler.java',base/'common/util/compat/RailcraftProjectiles.java',ROOT/'tests/RailcraftProjectilesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'RailcraftProjectilesTest'],check=True)
        self.assertIn('RailcraftProjectiles.register()', (base/'common/util/compat/RailcraftHelper.java').read_text())

    def test_etfuturum_magma_thermoelectric(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/thermo_stubs').rglob('*.java'))
        sources=[base/'api/energy/ThermoelectricHandler.java',base/'common/util/compat/EtFuturumThermoelectric.java',ROOT/'tests/EtFuturumThermoelectricTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'EtFuturumThermoelectricTest'],check=True)
        self.assertIn('EtFuturumThermoelectric.register()', (base/'common/util/compat/EtFuturumHelper.java').read_text())

    def test_ported_mineral_deposits(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/mineral_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'common/crafting/PortedMineralDeposits.java',ROOT/'tests/PortedMineralDepositsTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'PortedMineralDepositsTest'],check=True)
        content=(base/'common/IEContent.java').read_text()
        self.assertEqual(content.count('PortedMineralDeposits.sulfur()'),2)
        self.assertIn('PortedMineralDeposits.register()',content)
        self.assertIn('if(!empty && getDimensionTotalWeight(dim)>0)',(base/'api/tool/ExcavatorHandler.java').read_text())

    def test_metal_press_inventory_safety(self):
        root=ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'
        stubs=[ROOT/'tests/dynamic_press_stubs/net/minecraft/item/Item.java', ROOT/'tests/dynamic_press_stubs/net/minecraft/item/ItemStack.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[root/'MetalPressInventorySafety.java',ROOT/'tests/MetalPressInventorySafetyTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'MetalPressInventorySafetyTest'],check=True)
        machine=(root/'TileEntityMetalPress.java').read_text()
        for check in ('MetalPressInventorySafety.loadProgress(', 'MetalPressInventorySafety.canMerge(', 'amount <= 0', '(long)master.inventory[slot].stackSize'):
            self.assertIn(check,machine)

    def test_dynamic_press_packing(self):
        root=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/dynamic_press_stubs').rglob('*.java'))
        sources=[root/'common/crafting/DynamicPressPacking.java',root/'client/nei/DynamicPressNEI.java',ROOT/'tests/DynamicPressPackingTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'DynamicPressPackingTest'],check=True)
        machine=(root/'common/blocks/metal/TileEntityMetalPress.java').read_text()
        self.assertEqual(machine.count('DynamicPressPacking.findAfterRegistered('),4)
        self.assertIn('DynamicPressNEI.usages(', (root/'client/nei/NEIMetalPressHandler.java').read_text())
        self.assertIn('this.curRecipes[slot] = null;',machine)

    def test_nexus_exact_stack_mapping(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/haswellnexus'
        stubs=list((ROOT/'tests/nexus_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'NexusStackMapping.java',base/'NexusAuditCounts.java',ROOT/'tests/NexusStackMappingTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'NexusStackMappingTest'],check=True)

    def test_nexus_partial_sync_and_optional_audit(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/haswellnexus'
        stubs=list((ROOT/'tests/nexus_audit_stubs').rglob('*.java'))
        sources=[ROOT/'src/main/java/blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java',ROOT/'src/main/java/blusunrize/immersiveengineering/api/crafting/BlueprintIngredientAllocation.java',base/'NexusInputAlternatives.java',base/'NexusStackMapping.java',base/'NexusAuditCounts.java',base/'NexusFurnaceSync.java',base/'NexusArcSync.java',base/'NexusPreferenceSync.java',base/'NexusPressSync.java',base/'NexusCraftingSync.java',base/'NexusVanillaCraftingSync.java',base/'NexusMachineSync.java',base/'NexusRecyclingSync.java',base/'NexusBlueprintSync.java',base/'NexusClocheSync.java',base/'NexusMixerSync.java',base/'NexusRegistryAudit.java',ROOT/'tests/NexusRegistryAuditTest.java',ROOT/'tests/NexusFurnaceSyncTest.java',ROOT/'tests/NexusArcSyncTest.java',ROOT/'tests/NexusPreferenceSyncTest.java',ROOT/'tests/NexusPressSyncTest.java',ROOT/'tests/NexusCraftingSyncTest.java',ROOT/'tests/NexusPartialIntegrationTest.java',ROOT/'tests/NexusMachineSyncTest.java',ROOT/'tests/NexusRecyclingMappingTest.java',ROOT/'tests/NexusVanillaCraftingSyncTest.java',ROOT/'tests/NexusBlueprintSyncTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'NexusRegistryAuditTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusFurnaceSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusArcSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusPreferenceSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusPressSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusCraftingSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusPartialIntegrationTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusMachineSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusRecyclingMappingTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusVanillaCraftingSyncTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusBlueprintSyncTest'],check=True)
        source=(ROOT/'src/main/java/blusunrize/immersiveengineering/ImmersiveEngineering.java').read_text()
        self.assertIn('NexusRegistryAudit.run()',source)
        excavator=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/metal/TileEntityExcavator.java').read_text()
        self.assertIn('NexusRecyclingSync.output(mineral.getRandomOre(this.worldObj.rand))',excavator)

    def test_wirecutter_crafting_remainder(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering/common/items'
        stubs=list((ROOT/'tests/wirecutter_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'WirecutterCrafting.java',ROOT/'tests/WirecutterCraftingTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'WirecutterCraftingTest'],check=True)
        item=(base/'ItemIETool.java').read_text()
        self.assertIn('WirecutterCrafting.remainder(stack,Config.getInt("cutterDurability"))',item)
        recipes=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/IERecipes.java').read_text()
        self.assertIn('if(Config.getBoolean("prototype_survival_recipes"))',recipes)
        self.assertIn('PortedWireRecipes.registerCutting',recipes)

    def test_ported_processing_recipes(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=[p for p in (ROOT/'tests/sponge_stubs').rglob('*.java') if p.name!='Blocks.java']
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java']
        stubs += list((ROOT/'tests/ported_processing_stubs').rglob('*.java'))
        sources=[base/'api/crafting/CrusherRecipe.java',base/'api/crafting/MixerIngredientAllocation.java',base/'api/crafting/ArcAdditiveAllocation.java',base/'api/crafting/ArcFurnaceRecipe.java',base/'common/blocks/metal/ArcOutputSafety.java',ROOT/'tests/ArcOutputSafetyTest.java',base/'common/util/compat/TConstructAlloys.java',base/'common/util/compat/TConstructAluminumBrass.java',base/'common/util/compat/EnderIOArcRecipes.java',base/'common/util/compat/EnderIOLateAlloys.java',base/'api/crafting/MetalPressRecipe.java',base/'api/energy/DieselHandler.java',base/'common/crafting/PortedProcessingRecipes.java',base/'common/crafting/PortedMetalPressRecipes.java',base/'common/crafting/PortedPressPackingRecipes.java',base/'common/crafting/PortedWireRecipes.java',base/'common/crafting/PortedEngineeringRecipes.java',ROOT/'tests/PortedEngineeringRecipesTest.java',ROOT/'tests/PortedWireRecipesTest.java',ROOT/'tests/PressPackingRecipesTest.java',ROOT/'tests/PortedProcessingRecipesTest.java',ROOT/'tests/PortedMetalPressTest.java',ROOT/'tests/ArcRecipeMatchingTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'PortedProcessingRecipesTest'],check=True)
            subprocess.run(['java','-cp',output,'PortedMetalPressTest'],check=True)
            subprocess.run(['java','-cp',output,'PortedWireRecipesTest'],check=True)
            subprocess.run(['java','-cp',output,'PortedEngineeringRecipesTest'],check=True)
            subprocess.run(['java','-cp',output,'PressPackingRecipesTest'],check=True)
            subprocess.run(['java','-cp',output,'ArcRecipeMatchingTest'],check=True)
            subprocess.run(['java','-cp',output,'ArcOutputSafetyTest'],check=True)
        arc=(base/'common/blocks/metal/TileEntityArcFurnace.java').read_text()
        self.assertIn('recipe.planAdditives(additiveSlots)',arc)
        self.assertIn('int inputSize = recipe.getInputSize();',arc)
        self.assertIn('ArcOutputSafety.fits(this.inventory[22], recipe.slag)',arc)
        recipes=(base/'common/IERecipes.java').read_text()
        self.assertIn('PortedWireRecipes.registerCoils(new ItemStack(IEContent.itemWireCoil))',recipes)
        self.assertIn('PortedEngineeringRecipes.register(',recipes)
        self.assertIn('PortedEngineeringRecipes.registerMaterialAlternatives(',recipes)
        self.assertIn('PortedEngineeringRecipes.registerComponentAlternatives(',recipes)
        self.assertIn('PortedEngineeringRecipes.registerWoodenAlternatives(',recipes)
        self.assertIn('PortedEngineeringRecipes.registerMachineAlternatives(',recipes)
        self.assertIn('PortedEngineeringRecipes.registerMachineOres(', (base/'common/IEContent.java').read_text())
        self.assertIn('PortedEngineeringRecipes.registerTreatedFenceOre(', (base/'common/IEContent.java').read_text())
        self.assertIn('PortedEngineeringRecipes.registerMaterialOres(', (base/'common/IEContent.java').read_text())
        self.assertIn('PortedEngineeringRecipes.registerScaffoldingOres(', (base/'common/IEContent.java').read_text())
        self.assertIn('PortedWireRecipes.registerOres(new ItemStack(itemMaterial))',(base/'common/IEContent.java').read_text())
        for name in ('copper','electrum','aluminum','steel'):
            self.assertTrue((ROOT/('src/main/resources/assets/immersiveengineering/textures/items/material_wire_'+name+'.png')).read_bytes().startswith(b'\x89PNG\r\n\x1a\n'))
        self.assertIn('oreOutputSecondaries.put("Lapis", new Object[]{"dustSulfur",.15f})',recipes)
        self.assertIn('new Object[]{"dustPlatinum",.1f}',recipes)
        self.assertNotIn('"dustPlatium"',recipes)
        self.assertIn('"fuelCoke", 2400',recipes)
        self.assertIn('"oreRedgranite"+ore, energy, secondary,secChance, "dustGraniteRed"',recipes)
        self.assertIn('!name.startsWith("rod") || !ApiUtils.isExistingOreName("stick"+ore)',recipes)
        for metal,base_name,additive in ((5,'Copper','Nickel'),(5,'Nickel','Copper'),(6,'Gold','Silver'),(6,'Silver','Gold')):
            self.assertIn('addOreDictAlloyingRecipe(new ItemStack(IEContent.itemMetal,2,%d), "%s", 100,512, "dust%s")' % (metal,base_name,additive),recipes)
        self.assertIn('TConstructAlloys.register()', (base/'common/util/compat/TConstructHelper.java').read_text())
        self.assertIn('TConstructAluminumBrass.register()', (base/'common/util/compat/TConstructHelper.java').read_text())
        self.assertIn('EnderIOLateAlloys.register()', (base/'common/util/compat/EnderIOHelper.java').read_text())

    def test_ported_component_blueprint_registration(self):
        recipes=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/IERecipes.java').read_text()
        existing=recipes.index('BlueprintCraftingRecipe.addRecipe("electrode"')
        iron=recipes.index('BlueprintCraftingRecipe.addRecipe("components", new ItemStack(IEContent.itemMaterial,1,11)')
        steel=recipes.index('BlueprintCraftingRecipe.addRecipe("components", new ItemStack(IEContent.itemMaterial,1,12)')
        self.assertLess(existing,iron)
        self.assertLess(iron,steel)
        self.assertIn('"plateIron", "plateIron", "ingotCopper"',recipes[iron:steel])
        self.assertIn('"plateSteel", "plateSteel", "ingotCopper"',recipes[steel:steel+250])
        self.assertIn('blueprintCategories.indexOf("components")',recipes[steel:steel+400])
        for lang in ('en_US','ru_RU'):
            self.assertIn('desc.ImmersiveEngineering.info.blueprint.components=',(ROOT/('src/main/resources/assets/immersiveengineering/lang/'+lang+'.lang')).read_text())

    def test_fluid_producer_nei(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/diesel_api_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java', ROOT/'tests/optional_squeezer_stubs/blusunrize/immersiveengineering/common/IEContent.java']
        stubs += list((ROOT/'tests/fluid_producer_nei_stubs').rglob('*.java'))
        sources=[base/'api/energy/DieselHandler.java']+[base/('client/nei/'+n+'.java') for n in ['FluidProducerNEI','FluidContainerNEILookup','NEISqueezerHandler','NEIFermenterHandler','NEIRefineryHandler','NEICokeOvenHandler','NEIBlastFurnaceHandler']]+[base/'api/crafting/BlastFurnaceRecipe.java',base/'api/crafting/CokeOvenRecipe.java',ROOT/'tests/FluidProducerNEITest.java',ROOT/'tests/RefineryNEITest.java',ROOT/'tests/CokeOvenNEITest.java',ROOT/'tests/BlastFurnaceNEITest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'FluidProducerNEITest'],check=True)
            subprocess.run(['java','-cp',output,'RefineryNEITest'],check=True)
            subprocess.run(['java','-cp',output,'CokeOvenNEITest'],check=True)
            subprocess.run(['java','-cp',output,'BlastFurnaceNEITest'],check=True)

    def test_diesel_recipe_manual_empty_inputs(self):
        root=ROOT/'src/main/java/blusunrize/immersiveengineering/api/energy/DieselHandler.java'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/diesel_api_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java', ROOT/'tests/optional_squeezer_stubs/blusunrize/immersiveengineering/common/IEContent.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[root,ROOT/'tests/DieselRecipeManualTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'DieselRecipeManualTest'],check=True)

    def test_potion_bullet_recipe_and_nei(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/speedloader_recipe_stubs').rglob('*.java'))+list((ROOT/'tests/speedloader_nei_stubs').rglob('*.java'))+list((ROOT/'tests/potion_bullet_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/blueprint_nei_stubs/codechicken/nei/PositionedStack.java', ROOT/'tests/blueprint_nei_stubs/codechicken/nei/recipe/GuiRecipe.java', ROOT/'tests/blueprint_nei_stubs/codechicken/nei/recipe/TemplateRecipeHandler.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'common/crafting/RecipePotionBullets.java',base/'client/nei/NEIPotionBulletHandler.java',ROOT/'tests/PotionBulletTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'PotionBulletTest'],check=True)
        self.assertIn('registerDualHandler(new NEIPotionBulletHandler())',(base/'client/nei/NEIConfig.java').read_text())
        for lang in ('en_US','ru_RU'):
            self.assertIn('desc.ImmersiveEngineering.potionBullet.nei=',(ROOT/('src/main/resources/assets/immersiveengineering/lang/'+lang+'.lang')).read_text())

    def test_speedloader_nei_recipe(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/speedloader_recipe_stubs').rglob('*.java'))+list((ROOT/'tests/speedloader_nei_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/blueprint_nei_stubs/codechicken/nei/PositionedStack.java', ROOT/'tests/blueprint_nei_stubs/codechicken/nei/recipe/GuiRecipe.java', ROOT/'tests/blueprint_nei_stubs/codechicken/nei/recipe/TemplateRecipeHandler.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'common/crafting/RecipeSpeedloaderLoad.java',base/'client/nei/NEISpeedloaderHandler.java',ROOT/'tests/NEISpeedloaderTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'NEISpeedloaderTest'],check=True)
        self.assertIn('registerDualHandler(new NEISpeedloaderHandler())',(base/'client/nei/NEIConfig.java').read_text())

    def test_speedloader_crafting_recipe(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/speedloader_recipe_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'common/crafting/RecipeSpeedloaderLoad.java',ROOT/'tests/RecipeSpeedloaderLoadTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'RecipeSpeedloaderLoadTest'],check=True)
        recipes=(base/'common/IERecipes.java').read_text()
        self.assertIn('GameRegistry.addRecipe(new RecipeSpeedloaderLoad())',recipes)
        self.assertIn('RecipeSpeedloaderLoad.class, RecipeSorter.Category.SHAPED',recipes)

    def test_processing_fluid_output(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/metal'
        stubs=[ROOT/'tests/sponge_stubs/net/minecraftforge/fluids/Fluid.java', ROOT/'tests/sponge_stubs/net/minecraftforge/fluids/FluidStack.java', ROOT/'tests/processing_fluid_stubs/net/minecraftforge/fluids/FluidTank.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'ProcessingFluidOutput.java',ROOT/'tests/ProcessingFluidOutputTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'ProcessingFluidOutputTest'],check=True)
        for name in ('Squeezer','Fermenter','Refinery'):
            machine=(base/('TileEntity'+name+'.java')).read_text()
            self.assertIn('fluidOutput.transfer(source,new ProcessingFluidOutput.Receiver()',machine)
            self.assertIn('ItemStack filledContainer = (',machine)

    def test_diesel_processing_safety(self):
        root=ROOT/'src/main/java/blusunrize/immersiveengineering/api/energy/DieselHandler.java'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/diesel_api_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java', ROOT/'tests/optional_squeezer_stubs/blusunrize/immersiveengineering/common/IEContent.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[root,ROOT/'tests/DieselProcessingSafetyTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'DieselProcessingSafetyTest'],check=True)
        for name in ('TileEntitySqueezer','TileEntityFermenter'):
            machine=(ROOT/('src/main/java/blusunrize/immersiveengineering/common/blocks/metal/'+name+'.java')).read_text()
            self.assertIn('DieselHandler.canFitProcessingOutputs(',machine)
            self.assertIn('input.stackSize>=required',machine)
            self.assertIn('DieselHandler.maxProcessingBatch(',machine)

    def test_squeezer_vanilla_seed_yields(self):
        content=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        for seed, amount in [('wheat_seeds',80),('pumpkin_seeds',40),('melon_seeds',20)]:
            self.assertIn('DieselHandler.addSqueezerRecipe(Items.%s, 80, new FluidStack(fluidPlantoil, %d), null)' % (seed, amount), content)
        self.assertIn('DieselHandler.addSqueezerRecipe(itemSeeds, 80, new FluidStack(fluidPlantoil, 120), null)',content)

    def test_forestry_biodiesel_fuel(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=[ROOT/'tests/sponge_stubs/net/minecraftforge/fluids/Fluid.java',ROOT/'tests/sponge_stubs/net/minecraftforge/fluids/FluidStack.java']+list((ROOT/'tests/forestry_fuel_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[base/'common/util/compat/ForestryBiodieselFuel.java',ROOT/'tests/ForestryBiodieselFuelTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'ForestryBiodieselFuelTest'],check=True)
        helper=(base/'common/util/compat/ForestryHelper.java').read_text()
        self.assertIn('if(ForestryAPI.activeMode!=null)',helper)
        self.assertIn('ForestryBiodieselFuel.register(',helper)

    def test_forestry_honey_recipes(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/diesel_api_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java', ROOT/'tests/optional_squeezer_stubs/blusunrize/immersiveengineering/common/IEContent.java']
        sources=[base/'api/energy/DieselHandler.java',base/'common/util/compat/ForestryHoneyRecipes.java',ROOT/'tests/ForestryHoneyRecipesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'ForestryHoneyRecipesTest'],check=True)
        self.assertIn('ForestryHoneyRecipes.register()', (base/'common/util/compat/ForestryHelper.java').read_text())

    def test_optional_squeezer_recipes(self):
        source=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/OptionalSqueezerRecipes.java'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))+list((ROOT/'tests/diesel_api_stubs').rglob('*.java'))
        stubs += [ROOT/'tests/optional_squeezer_stubs/net/minecraftforge/oredict/OreDictionary.java', ROOT/'tests/optional_squeezer_stubs/blusunrize/immersiveengineering/common/IEContent.java']
        diesel=ROOT/'src/main/java/blusunrize/immersiveengineering/api/energy/DieselHandler.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[diesel,source,ROOT/'tests/OptionalSqueezerRecipesTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'OptionalSqueezerRecipesTest'],check=True)
        compat=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat'
        self.assertIn('OptionalSqueezerRecipes.registerCanola()', (compat/'ActuallyAdditionsHelper.java').read_text())
        self.assertIn('OptionalSqueezerRecipes.registerBeetroot()', (compat/'EtFuturumHelper.java').read_text())

    def test_thermal_chemthrower_effects(self):
        source=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalChemthrowerEffects.java'
        stubs=list((ROOT/'tests/thermal_chem_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[source,ROOT/'tests/ThermalChemthrowerEffectsTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'ThermalChemthrowerEffectsTest'],check=True)
        self.assertIn('ThermalChemthrowerEffects.register()', (ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalFoundationHelper.java').read_text())

    def test_thermal_bottling_recipes(self):
        source=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalBottlingRecipes.java'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[source,ROOT/'tests/ThermalBottlingRecipesTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'ThermalBottlingRecipesTest'],check=True)
        self.assertIn('ThermalBottlingRecipes.registerDynamics()', (ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalDynamicsHelper.java').read_text())
        self.assertIn('ThermalBottlingRecipes.registerExpansion()', (ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalExpansionHelper.java').read_text())

    def test_et_futurum_sponge_recipe(self):
        source=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/EtFuturumSpongeRecipe.java'
        stubs=list((ROOT/'tests/sponge_stubs').rglob('*.java'))
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[source,ROOT/'tests/EtFuturumSpongeRecipeTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'EtFuturumSpongeRecipeTest'],check=True)
        helper=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/EtFuturumHelper.java').read_text()
        self.assertIn('EtFuturumSpongeRecipe.register()',helper)

    def test_turret_pose_clearance(self):
        root=ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/turret'
        sources=[root/'TurretMotionEnvelope.java',root/'TurretPoseClearance.java',ROOT/'tests/TurretPoseClearanceTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,sources)),check=True)
            subprocess.run(['java','-cp',output,'TurretPoseClearanceTest'],check=True)
        text=(ROOT/'src/main/resources/assets/immersiveengineering/models/gun_turret/gun_turret_fullsize.obj').read_text()
        vertices=[]; moving=set(); action=set(); group=None
        for line in text.splitlines():
            p=line.split()
            if not p: continue
            if p[0]=='v': vertices.append(tuple(map(float,p[1:])))
            elif p[0]=='o': group=p[1]
            elif p[0]=='f' and group in ('gun','action'):
                ids={int(ref.split('/')[0])-1 for ref in p[1:]}
                moving.update(ids)
                if group=='action': action.update(ids)
        self.assertTrue(moving and action)
        for i in moving:
            x,y,z=vertices[i]
            self.assertTrue(-.08525<=x<=.75 and .8125<=y<=1.9375 and -.75<=z<=1.)
            if i in action: self.assertLessEqual(z+.3125,1.)

    def test_turret_motion_envelope(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretMotionEnvelope.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source), str(ROOT / 'tests/TurretMotionEnvelopeTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'TurretMotionEnvelopeTest'], check=True)
        stubs=list((ROOT / 'tests/turret_clearance_stubs').rglob('*.java'))
        adapter=ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretMotionWorldClearance.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+[source,ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretPoseClearance.java',adapter,ROOT/'tests/TurretMotionWorldClearanceTest.java'])),check=True)
            subprocess.run(['java','-cp',output,'TurretMotionWorldClearanceTest'],check=True)
        text=(ROOT / 'src/main/resources/assets/immersiveengineering/models/gun_turret/gun_turret_fullsize.obj').read_text()
        vertices=[]; moving=set(); group=None
        for line in text.splitlines():
            parts=line.split()
            if not parts: continue
            if parts[0]=='v': vertices.append(tuple(map(float,parts[1:])))
            elif parts[0]=='o': group=parts[1]
            elif parts[0]=='f' and group in ('gun','action'):
                moving.update(int(ref.split('/')[0])-1 for ref in parts[1:])
        self.assertTrue(moving)
        for i in moving:
            x,y,z=vertices[i]
            self.assertLessEqual((x-.5)**2+(y-1)**2+(z-.5)**2, 1.34**2)
            self.assertLessEqual(((x-.5)**2+(y-1)**2+(z-.5)**2)**.5 + .3125, 1.34+.3125)
        for name in ('Tesla','GunTurret'):
            item=(ROOT / ('src/main/java/blusunrize/immersiveengineering/client/render/ItemRender'+name+'Prototype.java')).read_text()
            self.assertIn('renderFullModel()',item)

    def test_gun_turret_prototype_model(self):
        import importlib.util
        tool = ROOT / 'tools/prepare_gun_turret_prototype_model.py'
        spec = importlib.util.spec_from_file_location('gun_turret_prototype_model', tool)
        module = importlib.util.module_from_spec(spec); spec.loader.exec_module(module)
        models = ROOT / 'src/main/resources/assets/immersiveengineering/models/gun_turret'
        self.assertEqual(hashlib.sha256((models / 'gun_turret_upstream.obj').read_bytes()).hexdigest(), '9803d25ccf3ef6bed0d35b7ef53a17731b61352b0fead6b03553f676aab7c147')
        result = module.convert((models / 'gun_turret_upstream.obj').read_text())
        self.assertEqual(result, (models / 'gun_turret_prototype.obj').read_text())
        original = (models / 'gun_turret_upstream.obj').read_text()
        full = module.convert(original, full_size=True)
        self.assertEqual(full, (models / 'gun_turret_fullsize.obj').read_text())
        def records(text, kind): return [line for line in text.splitlines() if line.startswith(kind+' ')]
        original_vertices=[list(map(float,line.split()[1:])) for line in records(original,'v')]
        full_vertices=[list(map(float,line.split()[1:])) for line in records(full,'v')]
        self.assertEqual(original_vertices,full_vertices)
        self.assertEqual(records(original,'vt'),records(full,'vt'))
        self.assertEqual(sorted(records(original,'f')),sorted(records(full,'f')))
        self.assertAlmostEqual(max(v[1] for v in full_vertices),1.9375)
        # The original moving gun extends beyond the two vertical cells even at rest.
        # Do not assume full-size rendering is collision-safe merely because it is two blocks tall.
        self.assertLess(min(v[2] for v in full_vertices),-.74)
        self.assertLess(min(v[0] for v in full_vertices),-.08)
        vertices = [list(map(float, line.split()[1:])) for line in result.splitlines() if line.startswith('v ')]
        self.assertEqual(len(vertices), 256)
        self.assertTrue(all(0 <= axis <= 1 for vertex in vertices for axis in vertex))
        self.assertEqual(sum(line.startswith('f ') for line in result.splitlines()), 158)
        for name in ('base', 'gun', 'action'):
            self.assertIn('o ' + name + '\n', result)
        original = (models / 'gun_turret_upstream.obj').read_text()
        def groups(obj):
            result, current = {}, None
            for line in obj.splitlines():
                if line.startswith('o '):
                    current = line[2:]; result[current] = []
                elif line.startswith('f '): result[current].append(line)
            return result
        self.assertEqual(groups(original), groups(result))
        self.assertEqual(groups(original), groups(full))
        texture = ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/metal_device1_gun_turret.png'
        self.assertEqual(hashlib.sha256(texture.read_bytes()).hexdigest(), '3a1b6ef7dfb57425be709af0f0d907148d26a0461af95940a7487b233636f6a5')
        proxy = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/ClientProxy.java').read_text()
        self.assertIn('new blusunrize.immersiveengineering.client.render.TileRenderGunTurretPrototype()', proxy)
        self.assertIn('new blusunrize.immersiveengineering.client.render.ItemRenderGunTurretPrototype()', proxy)
        render = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderGunTurretPrototype.java').read_text()
        self.assertIn('GL11.GL_LINE_BIT', render)
        self.assertIn('renderTrace((TileEntityGunTurretPrototype)tile)', render)
        self.assertIn('TurretPairView.layout(turret)', render)
        self.assertIn('TurretMotionWorldClearance.clearSweep(', render)
        self.assertIn('FULL_MODEL.renderOnly("base")', render)
        self.assertIn('FULL_MODEL.renderOnly("gun")', render)
        self.assertIn('FULL_MODEL.renderOnly("action")', render)
        self.assertIn('MODEL.renderOnly("base")', render)
        self.assertIn('MODEL.renderOnly("gun")', render)
        self.assertIn('MODEL.renderOnly("action")', render)
        self.assertIn('TurretVisualAim.recoil(turret.getClientRecoilTicks(),partial)', render)
        self.assertIn('turret.getVisualYaw(partial)', render)
        self.assertIn('turret.getVisualPitch(partial)', render)
        sounds = ROOT / 'src/main/resources/assets/immersiveengineering'
        import json
        self.assertEqual(json.loads((sounds / 'sounds.json').read_text())['revolverFire']['sounds'], ['revolver_fire'])
        self.assertEqual(hashlib.sha256((sounds / 'sounds/revolver_fire.ogg').read_bytes()).hexdigest(),
                         '3f8376c716eaee44f3925cdef078bb56be32672898bd0768b6f2e31f072e1f85')

    def test_gun_turret_block(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/mixer_world_stubs').rglob('*.java')) + list((ROOT / 'tests/mixer_block_stubs').rglob('*.java'))
        stubs += [p for p in (ROOT / 'tests/tesla_block_stubs').rglob('*.java') if p.name != 'TileEntityTeslaCoil.java']
        stubs += list((ROOT / 'tests/gun_block_stubs').rglob('*.java'))
        sources = [ROOT / 'src/main/java/cofh/api/energy/IEnergyContainerItem.java', root / 'common/blocks/multiblocks/MixerLayout.java', METAL / 'PrototypeMachineOperationGuard.java', METAL/'TwoBlockTransactionGuard.java', METAL/'TwoBlockPlacementTransaction.java', METAL/'TwoBlockWorldWriteGuard.java', METAL/'TwoBlockMasterFactoryCapture.java', METAL / 'BlockGunTurretPrototype.java',
                   METAL / 'ItemBlockGunTurretPrototype.java', ROOT / 'tests/GunTurretBlockTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretBlockTest'], check=True)
        content = (root / 'common/IEContent.java').read_text()
        self.assertIn('ItemBlockGunTurretPrototype.class, "gunTurretPrototype"', content)
        self.assertIn('registerTile(blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype.class)', content)
        for lang in ('en_US', 'ru_RU'):
            self.assertIn('tile.ImmersiveEngineering.gunTurretPrototype.name=', (ROOT / ('src/main/resources/assets/immersiveengineering/lang/' + lang + '.lang')).read_text())

    def test_gun_turret_container(self):
        stubs=list((ROOT / 'tests/auto_gui_stubs').rglob('*.java'))+list((ROOT / 'tests/gun_gui_stubs').rglob('*.java'))
        sources=[ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui/ContainerGunTurretPrototype.java',ROOT / 'tests/GunTurretContainerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretContainerTest'],check=True)
        root=ROOT / 'src/main/java/blusunrize/immersiveengineering'
        self.assertIn('GUIID_GunTurretPrototype', (root / 'common/CommonProxy.java').read_text())
        self.assertIn('GuiGunTurretPrototype', (root / 'client/ClientProxy.java').read_text())
        for lang in ('en_US','ru_RU'):
            lines=(ROOT / ('src/main/resources/assets/immersiveengineering/lang/'+lang+'.lang')).read_text().splitlines()
            keys=('title','power','energy','range','redstone','targets','filter','output','charge','page','select','nameHelp',
                  'powerOn','powerOff','filterAllow','filterDeny','powerStateOn','powerStateOff','energyStateOut','energyStateIn',
                  'redstoneStateOn','redstoneStateOff','filterStateAllow','filterStateDeny','outputStateOn','outputStateOff','ammoSlot','casingSlot')
            for key in keys:
                entries=[line for line in lines if line.startswith('gui.ImmersiveEngineering.gunTurretPrototype.'+key+'=')]
                self.assertEqual(len(entries),1,(lang,key))
                self.assertTrue(entries[0].split('=',1)[1],(lang,key))
        gui=(root / 'client/gui/GuiGunTurretPrototype.java').read_text()
        self.assertIn('Keyboard.enableRepeatEvents(true)',gui)
        self.assertIn('Keyboard.enableRepeatEvents(false)',gui)
        self.assertIn('immersiveengineering:textures/gui/turret_prototype.png',gui)
        self.assertIn('tile.getStackInSlot(0)==null',gui)
        self.assertIn('tile.getStackInSlot(1)==null',gui)
        self.assertIn('tip.add(name)',gui)
        textures=ROOT/'src/main/resources/assets/immersiveengineering/textures/gui'
        for name,digest in (('turret_upstream.png','bb2d67bf4ded67a243d687671bc2807e009da35a3a2d0a2b922194cc4183d7ca'),
                            ('turret_prototype.png','4d60e36c7657fd397db1268d91e2d3ca4e42e2c712d9282e96d85873d4657a91')):
            data=(textures/name).read_bytes()
            self.assertEqual(hashlib.sha256(data).hexdigest(),digest)
            self.assertEqual(data[:8],b'\x89PNG\r\n\x1a\n')
            self.assertEqual(data[16:24],b'\x00\x00\x01\x00\x00\x00\x01\x00')
        self.assertIn('redstone.enabled=!tile.isEnabled()',gui)
        self.assertIn('tile.getGuiCharge()+" / 5"',gui)
        self.assertIn('tile.getGuiCooldown()+" / 5"',gui)
        for lang in ('en_US','ru_RU'):
            data=(ROOT / ('src/main/resources/assets/immersiveengineering/lang/'+lang+'.lang')).read_text()
            for key in ('redstoneLocked','filterLocked','chargingProgress','cooldownProgress','chargeIdle'):
                self.assertEqual(sum(line.startswith('gui.ImmersiveEngineering.gunTurretPrototype.'+key+'=') for line in data.splitlines()),1)
        for key in ('powerOn','powerOff','filterAllow','filterDeny','energyStateOut','energyStateIn','redstoneStateOn','redstoneStateOff','filterStateAllow','filterStateDeny','outputStateOn','outputStateOff'):
            self.assertIn('"'+key+'"',gui)

    def test_gun_turret_prototype(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources = [root / ('cofh/api/energy/' + name) for name in ('IEnergyStorage.java', 'EnergyStorage.java', 'IEnergyConnection.java', 'IEnergyReceiver.java', 'IEnergyProvider.java', 'IEnergyHandler.java', 'IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java', METAL / 'AutoWorkbenchItemOutput.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',
                    METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java', root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java', ROOT / 'tests/GunTurretPrototypeTest.java', ROOT / 'tests/GunTurretRecoilTest.java', ROOT / 'tests/GunTurretDragonSpreadTest.java', ROOT / 'tests/GunTurretPairTest.java', ROOT / 'tests/GunTurretPairedCombatTest.java', ROOT / 'tests/TwoBlockMasterDummyIntegrationTest.java', ROOT / 'tests/TwoBlockMasterLinkTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockMasterDummyIntegrationTest', 'turret'], check=True)
            subprocess.run(['java', '-cp', output, 'TwoBlockMasterLinkTest', 'turret'], check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretPrototypeTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretRecoilTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretDragonSpreadTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretPairTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GunTurretPairedCombatTest'], check=True)

    def test_gun_turret_charge_cycle(self):
        root = ROOT / 'src/main/java'
        stubs = list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources = [root / ('cofh/api/energy/' + name) for name in ('IEnergyStorage.java', 'EnergyStorage.java', 'IEnergyConnection.java', 'IEnergyReceiver.java', 'IEnergyProvider.java', 'IEnergyHandler.java', 'IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java', METAL / 'AutoWorkbenchItemOutput.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java', METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java', root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java', ROOT / 'tests/GunTurretCycleTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretCycleTest'],check=True)

    def test_gun_turret_projectile(self):
        root=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources=[root / ('cofh/api/energy/'+n) for n in ('IEnergyStorage.java','EnergyStorage.java','IEnergyConnection.java','IEnergyReceiver.java','IEnergyProvider.java','IEnergyHandler.java','IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java',METAL / 'AutoWorkbenchItemOutput.java',root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java',root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java',ROOT / 'tests/GunTurretProjectileTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretProjectileTest'],check=True)
        self.assertEqual(1, (root / 'blusunrize/immersiveengineering/common/IEContent.java').read_text().count('EntityTurretShot.class, "turretShot", 8'))
        self.assertIn('EntityTurretShot.class, new EntityRenderRevolvershot()', (root / 'blusunrize/immersiveengineering/client/ClientProxy.java').read_text())

    def test_gun_turret_buckshot(self):
        root=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources=[root / ('cofh/api/energy/'+n) for n in ('IEnergyStorage.java','EnergyStorage.java','IEnergyConnection.java','IEnergyReceiver.java','IEnergyProvider.java','IEnergyHandler.java','IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java',METAL / 'AutoWorkbenchItemOutput.java',root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java',root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java',ROOT / 'tests/GunTurretBuckshotTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretBuckshotTest'],check=True)

    def test_gun_turret_homing(self):
        root=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources=[root / ('cofh/api/energy/'+n) for n in ('IEnergyStorage.java','EnergyStorage.java','IEnergyConnection.java','IEnergyReceiver.java','IEnergyProvider.java','IEnergyHandler.java','IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java',METAL / 'AutoWorkbenchItemOutput.java',root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java',root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java',ROOT / 'tests/GunTurretHomingTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretHomingTest'],check=True)

    def test_gun_turret_energy(self):
        root=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources=[root / ('cofh/api/energy/'+n) for n in ('IEnergyStorage.java','EnergyStorage.java','IEnergyConnection.java','IEnergyReceiver.java','IEnergyProvider.java','IEnergyHandler.java','IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem.java',METAL / 'AutoWorkbenchItemOutput.java',root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java',root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java',ROOT / 'tests/GunTurretEnergyTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretEnergyTest'],check=True)

    def test_gun_turret_wolfpack(self):
        root=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources=[root / ('cofh/api/energy/'+n) for n in ('IEnergyStorage.java','EnergyStorage.java','IEnergyConnection.java','IEnergyReceiver.java','IEnergyProvider.java','IEnergyHandler.java','IEnergyContainerItem.java')]
        sources += [METAL / 'MixerChargeItem',METAL / 'AutoWorkbenchItemOutput']
        sources=[str(p)+'.java' if p.name in ('MixerChargeItem','AutoWorkbenchItemOutput') else p for p in sources]
        sources += [root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java', root / 'blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java',METAL/'TwoBlockMachineLayout.java', METAL/'TwoBlockMachineLink.java', METAL/'TwoBlockMachinePart.java', METAL/'TwoBlockMachineLinkStorage.java', METAL/'TwoBlockMachineResolver.java', METAL/'TileEntityTwoBlockMachineDummy.java', METAL / 'TileEntityGunTurretPrototype.java',root / 'blusunrize/immersiveengineering/common/entities/EntityTurretShot.java',ROOT / 'tests/GunTurretWolfpackTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GunTurretWolfpackTest'],check=True)

    def test_turret_visual_aim(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretVisualAim.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source), str(ROOT / 'tests/TurretVisualAimTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'TurretVisualAimTest'], check=True)

    def test_turret_target_rules(self):
        source = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/turret/TurretTargetRules.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source),
                            str(ROOT / 'tests/TurretTargetRulesTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'TurretTargetRulesTest'], check=True)

    def test_fluid_placer_world_preflight(self):
        root = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks/fluidplacer'
        stubs = list((ROOT / 'tests/gun_turret_stubs').rglob('*.java'))
        sources = [root / 'FluidPlacerSearch.java', root / 'FluidPlacerWorldCheck.java', ROOT / 'tests/FluidPlacerWorldCheckTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'FluidPlacerWorldCheckTest'], check=True)

    def test_fluid_placer_and_feedthrough_preflight(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks'
        sources = [base / 'fluidplacer/FluidPlacerSearch.java', base / 'feedthrough/FeedthroughPreflight.java',
                   ROOT / 'tests/FluidPlacerSearchTest.java', ROOT / 'tests/FeedthroughPreflightTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            for test in ('FluidPlacerSearchTest', 'FeedthroughPreflightTest'):
                subprocess.run(['java', '-cp', output, test], check=True)

    def test_feedthrough_world_and_fluid_transaction(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/blocks'
        stubs = ROOT / 'tests/feedthrough_world_stubs'
        sources = list(stubs.rglob('*.java')) + [base / 'feedthrough/FeedthroughPreflight.java',
                   base / 'feedthrough/FeedthroughWorldCheck.java', base / 'fluidplacer/FluidPlacementTransaction.java',
                   ROOT / 'tests/FeedthroughWorldCheckTest.java', ROOT / 'tests/FluidPlacementTransactionTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            for test in ('FeedthroughWorldCheckTest', 'FluidPlacementTransactionTest'):
                subprocess.run(['java', '-cp', output, test], check=True)

    def test_ported_blueprint_electronics_and_molds(self):
        root=ROOT / 'src/main/java'
        mt=ROOT / 'tests/mixer_mt_stubs'
        mc=ROOT / 'tests/mixer_stubs'
        stubs=list((ROOT / 'tests/blueprint_mt_stubs').rglob('*.java'))
        stubs += [mc / ('net/minecraft/item/'+name+'.java') for name in ('Item','ItemStack')]
        stubs += [mc / ('net/minecraft/nbt/'+name+'.java') for name in ('NBTBase','NBTTagCompound','NBTTagList')]
        stubs += [mc/'net/minecraft/block/Block.java',mc/'net/minecraftforge/oredict/OreDictionary.java']
        stubs += list(mt.rglob('*.java')) + list((mc/'net/minecraftforge/fluids').rglob('*.java'))
        base=root/'blusunrize/immersiveengineering'
        sources=[base/'api/crafting/BlueprintCraftingRecipe.java',base/'api/crafting/BlueprintIngredientAllocation.java',base/'api/crafting/MixerIngredientAllocation.java',base/'common/crafting/PortedBlueprintRecipes.java',base/'common/util/compat/haswellnexus/NexusStackMapping.java',base/'common/util/compat/haswellnexus/NexusInputAlternatives.java',base/'common/util/compat/haswellnexus/NexusBlueprintSync.java',ROOT/'tests/PortedBlueprintRecipesTest.java',ROOT/'tests/NexusBlueprintRealTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'PortedBlueprintRecipesTest'],check=True)
            subprocess.run(['java','-cp',output,'NexusBlueprintRealTest'],check=True)
        recipes=(base/'common/IERecipes.java').read_text()
        self.assertIn('PortedBlueprintRecipes.registerElectronics(',recipes)
        self.assertIn('PortedBlueprintRecipes.registerMolds(',recipes)
        self.assertIn('blueprintCategories.indexOf("molds")',recipes)
        self.assertIn('registerOre("electronTube", new ItemStack(itemMaterial,1,17))',(base/'common/IEContent.java').read_text())
        for name in ('electron_tube','circuit_board'):
            self.assertTrue((ROOT / ('src/main/resources/assets/immersiveengineering/textures/items/material_'+name+'.png')).read_bytes().startswith(b'\x89PNG\r\n\x1a\n'))

    def test_blueprint_minetweaker_port(self):
        root=ROOT / 'src/main/java'
        mt=ROOT / 'tests/mixer_mt_stubs'
        mc=ROOT / 'tests/mixer_stubs'
        stubs=list((ROOT / 'tests/blueprint_mt_stubs').rglob('*.java'))
        stubs += [mc / ('net/minecraft/item/'+name+'.java') for name in ('Item','ItemStack')]
        stubs += [mc / ('net/minecraft/nbt/'+name+'.java') for name in ('NBTBase','NBTTagCompound','NBTTagList')]
        stubs += [mc/'net/minecraft/block/Block.java',mc/'net/minecraftforge/oredict/OreDictionary.java']
        stubs += list(mt.rglob('*.java')) + list((mc/'net/minecraftforge/fluids').rglob('*.java'))
        sources=[root/'blusunrize/immersiveengineering/api/crafting/BlueprintCraftingRecipe.java',root/'blusunrize/immersiveengineering/api/crafting/BlueprintIngredientAllocation.java',root/'blusunrize/immersiveengineering/common/items/BlueprintOutputAmount.java',root/'blusunrize/immersiveengineering/common/items/BlueprintOutputGuard.java',root/'blusunrize/immersiveengineering/api/crafting/MixerIngredientAllocation.java',METAL/'AutoWorkbenchIngredientPlan.java',root/'blusunrize/immersiveengineering/common/util/compat/minetweaker/Blueprint.java',ROOT/'tests/BlueprintMineTweakerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'BlueprintMineTweakerTest'],check=True)
        container=(root/'blusunrize/immersiveengineering/common/gui/ContainerModWorkbench.java').read_text()
        slot=(root/'blusunrize/immersiveengineering/common/gui/IESlot.java').read_text()
        self.assertIn('mode!=0 || button!=0 || player.inventory.getItemStack()!=null',container)
        self.assertIn('if(slotObject instanceof IESlot.BlueprintOutput)return null;',container)
        self.assertIn('finally { permittedBlueprintOutput=previous; }',container)
        self.assertIn('((ContainerModWorkbench)container).mayTakeBlueprint(this)',slot)
        self.assertIn('MineTweakerAPI.registerClass(Blueprint.class)',(root/'blusunrize/immersiveengineering/common/util/compat/minetweaker/MTHelper.java').read_text())

    def test_garden_cloche_integrity(self):
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(METAL / 'GardenClocheIntegrity.java'), str(ROOT / 'tests/GardenClocheIntegrityTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheIntegrityTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('if (!hasIntactStructure()) return;', tile)
        self.assertIn('worldObj.blockExists(xCoord, y, zCoord)', tile)
        self.assertLess(tile.index('!hasIntactStructure()) return;'), tile.index('exportOutput();'))

    def test_garden_cloche_rules(self):
        source = METAL / 'GardenClocheLogic.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output, str(source),
                            str(METAL / 'ClocheOutputPlanner.java'), str(ROOT / 'tests/GardenClocheLogicTest.java'),
                            str(ROOT / 'tests/ClocheOutputPlannerTest.java')], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheLogicTest'], check=True)
            subprocess.run(['java', '-cp', output, 'ClocheOutputPlannerTest'], check=True)
        code = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('worldObj.isRemote', code)
        self.assertIn('ClocheOutputPlanner.plan', code)
        closing = code[code.index('ItemStack getStackInSlotOnClosing'):code.index('void setInventorySlotContents')]
        self.assertIn('if (slot == 0 || slot == 1) { progress = 0; progressRemainder=0; progressKey=null; visual.updateServer(false,0,false,1f); syncAppearance(); }', closing)
        self.assertIn('water.drain(fluidCost, true)', code)
        self.assertIn('energy.extractEnergy(energyCost, true) != energyCost', code)
        self.assertIn('energy.extractEnergy(energyCost, false)', code)
        config = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/Config.java').read_text()
        self.assertIn('Garden Cloche: RF per tick', config)
        self.assertIn('Garden Cloche: Fluid per dose', config)
        self.assertIn('Garden Cloche: Dose duration', config)
        self.assertIn('Garden Cloche: Growth percent', config)
        self.assertIn('Garden Cloche: Fluid fertilizer percent', config)
        self.assertIn('Garden Cloche: Solid fertilizer percent', config)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/garden_cloche.png').is_file())

    def test_imported_visual_assets_and_missing_sprite(self):
        import hashlib
        base = ROOT / 'src/main/resources/assets/immersiveengineering/textures'
        # SHA-256 of the original 1.12.2 resources, copied without resampling.
        expected = {
            'items/steelPickaxe.png': '8ca7b221aa8a4d2db9a3931d46720f2116c4cadded349c716a63b22644d8db7f',
            'items/steelChestplate.png': '172496837e93be01c5f7b218d33d77fbc36e7bf9b92b520993e619d0d2c142e7',
            'items/faradayHelmet.png': 'e463c28168c10ed7ebd91fe054e8713643ebc4640cdf9250d397a924b5872281',
            'items/powerpack.png': '82815018b94ba5ca63bbf15d108edf65b904652fdc014729f8fcde4502aa6030',
            'items/maintenanceKit.png': '5940a030a7f6c421cac6c3163a3040c4c294fcf3a88fd290c506ebec72b45a40',
            'models/armor/steel_layer_1.png': 'fb45820d36f3cda7e18212e98bf6393f5b387f8b263aae776897d1e3ca95c568',
            'models/armor/steel_layer_2.png': 'e4f0a2aed2ec118899227a686390c6e33866b6e950abff6deed5e92f6cb32383',
            'models/armor/faraday_layer_1.png': 'b9095ee065bef4ed237a55b9120a6e6968f7534b35170f6127641b65369f5cd5',
            'models/armor/faraday_layer_2.png': '67546d35cea583944957f7f6fdeed30df9d3d6a7f80887f6b15f7352a0a1b813',
            'models/armor/powerpack_layer_1.png': '9cd8c5e04c9187ae4e5c2656e7919ee349f709b0fda359dfac4e64d955421d4f',
        }
        for name, digest in expected.items():
            self.assertEqual(hashlib.sha256((base / name).read_bytes()).hexdigest(), digest, name)
        self.assertTrue((base / 'blocks/metal2_skycrateDispenser.png').is_file())
        for item in ('Earmuffs', 'Powerpack'):
            code = (ROOT / ('src/main/java/blusunrize/immersiveengineering/common/items/Item' + item + '.java')).read_text()
            self.assertIn('getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot)', code)
            self.assertIn('@SideOnly(Side.CLIENT)', code)

    def test_special_revolver_texture_fallback(self):
        import hashlib
        assets = ROOT / 'src/main/resources/assets/immersiveengineering/textures/revolvers'
        expected = {
            'revolver_rose.png': 'f71d28fbdf2a0e8c13a1c90188d4ecfe4a0558a9206fb1153f07d10d674860d1',
            'revolver_tesla.png': '3c0020c0e0d25dabbe8c0b435fe94f8f97e345d53a7fe24a1b5a5c0b14689c4b',
        }
        for name, digest in expected.items():
            self.assertEqual(hashlib.sha256((assets / name).read_bytes()).hexdigest(), digest)
        code = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/items/ItemRevolver.java').read_text()
        self.assertIn('catch(IOException missingTexture)', code)
        self.assertIn('revolverIcons.put(key, revolverDefaultTexture)', code)
        self.assertIn('return special != null ? special : this.revolverDefaultTexture;', code)
        self.assertIn('revolverIcons.clear()', code)

    def test_cloche_original_gui_and_expanded_inventory(self):
        import hashlib
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        tile = (base / 'common/blocks/metal/TileEntityGardenCloche.java').read_text()
        container = (base / 'common/gui/ContainerGardenCloche.java').read_text()
        gui = (base / 'client/gui/GuiGardenCloche.java').read_text()
        image = (ROOT / 'src/main/resources/assets/immersiveengineering/textures/gui/belljar.png').read_bytes()
        self.assertEqual(hashlib.sha256(image).hexdigest(), '179a5df16df30ae8a8004efbe9d9ae258bbb80c1b7feb157d704fab366a47897')
        self.assertIn('Utils.readInventory(nbt.getTagList("inventory", 10), 7)', tile)
        self.assertIn('private static final int[] OUTPUT = {3, 4, 5, 6}', tile)
        self.assertIn('if (slot<3 || slot>=7) return false;', tile)
        self.assertIn('ItemStack.areItemStackTagsEqual(a, b)', tile)
        self.assertIn('if (!products.isEmpty() && planned==null) return;', tile)
        self.assertIn('mergeItemStack(original, 7, 43, true)', container)
        self.assertIn('3 + i, 116 + i % 2 * 18, 34 + i / 2 * 18', container)
        self.assertIn('tile.getFertilizerTicks()', gui)
        self.assertIn('tile.getWaterTank()', gui)

    def test_cloche_real_tile_with_world_stubs(self):
        base=ROOT / 'src/main/java'
        stubs=list((ROOT / 'tests/cloche_tile_stubs').rglob('*.java'))
        sources=[base / ('cofh/api/energy/'+name+'.java') for name in ('EnergyStorage','IEnergyStorage','IEnergyConnection','IEnergyReceiver')]
        sources += [base / ('blusunrize/immersiveengineering/api/crafting/'+name+'.java') for name in ('GardenClocheRecipe','GardenClocheFertilizer','GardenClocheFluidFertilizer')]
        sources += [METAL / (name+'.java') for name in ('TileEntityGardenCloche','GardenClocheIntegrity','GardenClocheLogic','GardenClocheCropSelection','GardenClocheSoil','GardenClocheVisualState','GardenClocheProgressKey','GardenClocheInventorySnapshot','GardenClochePorts','GardenClocheManualNutrient','MixerDynamicFluidContainer','ClocheOutputPlanner','AutoWorkbenchItemOutput','MixerRemainderResolver')]
        sources += [base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheMushroomCompat.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheNatura.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheBiomesOPlenty.java', ROOT / 'tests/GardenClocheNaturaTileTest.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheHarvestCraft.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheActuallyAdditions.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheMagicalCrops.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheExtraUtilities.java', base / 'blusunrize/immersiveengineering/common/util/compat/GardenClocheMFR.java', ROOT / 'tests/GardenClocheMFRTest.java', ROOT / 'tests/GardenClocheTileTest.java', ROOT / 'tests/GardenClocheManualWaterTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GardenClocheTileTest'],check=True)
            subprocess.run(['java','-cp',output,'GardenClocheNaturaTileTest'],check=True)
            subprocess.run(['java','-cp',output,'GardenClocheManualWaterTest'],check=True)
            subprocess.run(['java','-cp',output,'GardenClocheMFRTest'],check=True)

    def test_cloche_progress_and_inventory_snapshots(self):
        stubs = ROOT / 'tests/mixer_stubs/net/minecraft'
        sources = [stubs / 'block/Block.java', stubs / 'item/Item.java', stubs / 'item/ItemStack.java',
                   stubs / 'nbt/NBTBase.java', stubs / 'nbt/NBTTagCompound.java', stubs / 'nbt/NBTTagList.java',
                   METAL / 'GardenClocheProgressKey.java', METAL / 'GardenClocheInventorySnapshot.java',
                   ROOT / 'tests/GardenClocheProgressKeyTest.java', ROOT / 'tests/GardenClocheInventorySnapshotTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            for name in ('GardenClocheProgressKeyTest', 'GardenClocheInventorySnapshotTest'):
                subprocess.run(['java', '-cp', output, name], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('GardenClocheProgressKey.create(inventory[1],inventory[0],results,stem,cropSpeed,cropReset,cropDivisor,fertilizerEffective)', tile)
        self.assertIn('boolean inventoryUnchanged=snapshot.unchanged(inventory)', tile)
        self.assertIn('tankBefore.isFluidEqual(tankNow)', tile)
        self.assertIn('nbt.setTag("clocheProgressKey",progressKey.copy())', tile)
        self.assertIn('catch (RuntimeException failedCallback)', tile)

    def test_cloche_visual_prediction(self):
        stubs = list((ROOT / 'tests/cloche_visual_stubs').rglob('*.java'))
        sources = [METAL / 'GardenClocheLogic.java', METAL / 'GardenClocheVisualState.java', ROOT / 'tests/GardenClocheVisualStateTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheVisualStateTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        render = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderGardenCloche.java').read_text()
        self.assertIn('visual.tickClient()', tile)
        self.assertIn('worldObj.spawnParticle("reddust"', tile)
        self.assertIn('changed || completed || newDose ||', tile)
        self.assertIn('if (descPacket) visual.read(', tile)
        self.assertIn('nbt.removeTag("clocheVisualActive")', tile)
        self.assertIn('tile.getVisualProgress(partialTicks)', render)
        self.assertLess(render.index('renderSoil(cloche);'), render.index('renderPlant(cloche, partialTicks);'))
        self.assertIn('GardenClocheSoil.dirt(soil) ? Blocks.farmland.getIcon(1,7)', render)

    def test_cloche_builtin_soil_rules(self):
        stubs = list((ROOT / 'tests/cloche_soil_stubs').rglob('*.java'))
        sources = [METAL / 'GardenClocheSoil.java', ROOT / 'tests/GardenClocheSoilTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheSoilTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        for rule in ('dirt', 'sand', 'mushrooms', 'soulSand', 'builtin'):
            self.assertIn('GardenClocheSoil.'+rule+'(', tile)

    def test_cloche_custom_crop_visual_and_growth_priority(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'common/blocks/metal/GardenClocheCropSelection.java', ROOT / 'tests/GardenClocheCropSelectionTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheCropSelectionTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        render = (base / 'client/render/TileRenderGardenCloche.java').read_text()
        self.assertIn('GardenClocheCropSelection.builtinStem(inventory[1], builtin)', tile)
        self.assertIn('GardenClocheCropSelection.additional(seed, soil, builtin)', render)
        self.assertIn('GardenClocheCropSelection.builtinStem(seed, builtin)', render)
        self.assertIn('boolean cactus = builtin &&', render)
        self.assertIn('builtin && item == Items.reeds', render)
        self.assertIn('builtin && item == IEContent.itemSeeds', render)
        self.assertIn('finally\n\t\t{\n\t\t\tGL11.glPopAttrib();\n\t\t\tGL11.glPopMatrix();', render)
        self.assertIn('Math.max(0, Math.min(MAX_PROGRESS, value))', tile)
        self.assertIn('seed.stackSize <= 0', tile)

    def test_cloche_actually_additions_recipes(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFertilizer.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', base / 'common/util/compat/GardenClocheActuallyAdditions.java', ROOT / 'tests/GardenClocheActuallyAdditionsTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheActuallyAdditionsTest'], check=True)
        self.assertIn('moduleClasses.put("ActuallyAdditions", ActuallyAdditionsHelper.class)', (base / 'common/util/compat/IECompatModule.java').read_text())
        self.assertIn('GardenClocheActuallyAdditions.register()', (base / 'common/util/compat/ActuallyAdditionsHelper.java').read_text())

    def test_cloche_restored_optional_crops(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base/'api/crafting/GardenClocheRecipe.java'] + [base/('common/util/compat/GardenCloche'+name+'.java') for name in ('Growthcraft','EtFuturum','TConstruct')] + [ROOT/'tests/GardenClocheRestoredCompatTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'GardenClocheRestoredCompatTest'],check=True)
        modules=(base/'common/util/compat/IECompatModule.java').read_text()
        for name in ('Rice','Hops','Grapes','Bamboo','Apples'):
            self.assertIn('moduleClasses.put("Growthcraft|'+name+'", Growthcraft'+name+'Helper.class)',modules)
            self.assertIn('GardenClocheGrowthcraft.'+name.lower()+'()', (base/('common/util/compat/Growthcraft'+name+'Helper.java')).read_text())
        self.assertIn('GardenClocheTConstruct.register()', (base/'common/util/compat/TConstructHelper.java').read_text())
        self.assertIn('GardenClocheEtFuturum.register()', (base/'common/util/compat/EtFuturumHelper.java').read_text())
        self.assertIn('GardenClocheEtFuturum.registerExtras()', (base/'common/util/compat/EtFuturumHelper.java').read_text())

    def test_cloche_natura_biomes_crops(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', base / 'common/util/compat/GardenClocheMushroomCompat.java', base / 'common/util/compat/GardenClocheNatura.java', base / 'common/util/compat/GardenClocheBiomesOPlenty.java', ROOT / 'tests/GardenClocheNaturaBiomesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheNaturaBiomesTest'], check=True)
        modules = (base / 'common/util/compat/IECompatModule.java').read_text()
        self.assertIn('moduleClasses.put("Natura", NaturaHelper.class)', modules)
        self.assertIn('moduleClasses.put("BiomesOPlenty", BiomesOPlentyHelper.class)', modules)
        self.assertIn('customRecipe.getRenderStage(growth)', (base / 'client/render/TileRenderGardenCloche.java').read_text())

    def test_cloche_extra_utilities_ender_lily(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', base / 'common/util/compat/GardenClocheExtraUtilities.java', ROOT / 'tests/GardenClocheExtraUtilitiesTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheExtraUtilitiesTest'], check=True)
        self.assertIn('GardenClocheExtraUtilities.register()', (base / 'common/util/compat/ExtraUtilsHelper.java').read_text())

    def test_cloche_magical_crops_recipes(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', base / 'common/util/compat/GardenClocheMagicalCrops.java', ROOT / 'tests/GardenClocheMagicalCropsTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheMagicalCropsTest'], check=True)
        self.assertIn('moduleClasses.put("magicalcrops", MagicalCropsHelper.class)', (base / 'common/util/compat/IECompatModule.java').read_text())
        self.assertIn('GardenClocheMagicalCrops.register()', (base / 'common/util/compat/MagicalCropsHelper.java').read_text())

    def test_cloche_harvestcraft_recipes(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java')) + list((ROOT / 'tests/cloche_harvest_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', base / 'common/util/compat/GardenClocheHarvestCraft.java', ROOT / 'tests/GardenClocheHarvestCraftTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheHarvestCraftTest'], check=True)
        helper = (base / 'common/util/compat/HarvestCraftHelper.java').read_text()
        self.assertIn('GardenClocheHarvestCraft.registerCrops()', helper)
        self.assertIn('GardenClocheHarvestCraft.registerFruitTrees()', helper)

    def test_cloche_nei_recipe_discovery(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = list((ROOT / 'tests/cloche_nei_stubs').rglob('*.java'))
        sources = [base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'client/nei/NEIGardenClocheHandler.java', ROOT / 'tests/GardenClocheNEITest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheNEITest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('return harvestFor(inventory[1], inventory[0])', tile)
        self.assertIn('ItemStack[] builtin = builtinHarvest(seed, soil)', tile)
        config = (base / 'client/nei/NEIConfig.java').read_text()
        self.assertIn('registerDualHandler(new NEIGardenClocheHandler())', config)

    def test_cloche_extra_crops_and_russian_hemp(self):
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        for crop in ('pumpkin_seeds', 'melon_seeds', 'nether_wart', 'reeds', 'cactus', 'red_mushroom', 'brown_mushroom'):
            self.assertIn(crop, tile)
        soil_rules = (METAL / 'GardenClocheSoil.java').read_text()
        for soil in ('Blocks.dirt', 'Blocks.sand', 'Blocks.soul_sand', 'Blocks.mycelium'):
            self.assertIn(soil, soil_rules)
        lang = (ROOT / 'src/main/resources/assets/immersiveengineering/lang/ru_RU.lang').read_text()
        self.assertIn('item.ImmersiveEngineering.seed.hemp.name=Семена технической конопли', lang)

    def test_cloche_original_item_model_assets(self):
        import hashlib
        root = ROOT / 'src/main/resources/assets/immersiveengineering'
        expected = {
            'models/belljar_legacy.obj': '34a92a90da9c627ced37da4d91621e688e2c07f3d33376586253681ac8099226',
            'textures/models/belljar.png': '5140e22a94f4eae96ab4567cdafcd92c39eaf0e1120923f6a1fb5e4a6e1a3ca8',
            'textures/models/belljar_wood.png': 'c42e76c84a779c5a6b147a9f0fe5db1902276cf70071b97da2d98494d2b3b726',
        }
        for name, digest in expected.items():
            self.assertEqual(hashlib.sha256((root / name).read_bytes()).hexdigest(), digest)
        model = (root / 'models/belljar_legacy.obj').read_text()
        for group in ('glass', 'base_a', 'base_b', 'farmland'):
            self.assertIn('o ' + group + '\n', model)
        self.assertNotIn('usemtl', model)
        proxy = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/ClientProxy.java').read_text()
        self.assertIn('new blusunrize.immersiveengineering.client.render.ItemRenderGardenCloche()', proxy)

    def test_cloche_multiblock_guards(self):
        block = (METAL / 'BlockGardenCloche.java').read_text()
        item = (METAL / 'ItemBlockGardenCloche.java').read_text()
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        renderer = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderGardenCloche.java').read_text()
        self.assertIn('LEGACY = 0, BASE = 3', block)
        self.assertIn('world.restoringBlockSnapshots', block)
        self.assertIn('Protection.cantBreak(player, x, py, z)', block)
        self.assertIn('Protection.cantInteract', block)
        self.assertIn('TileEntityGardenCloche.isManualWaterContainer(player.getHeldItem())', block)
        self.assertIn('.fillHeldWater(player,y,side)', block)
        self.assertIn('.drainHeldContainer(player,y,side)', block)
        self.assertIn('GardenClocheManualNutrient.resolve(player.getHeldItem())', block)
        self.assertIn('.fillHeldNutrient(player,y,side)', block)
        self.assertIn('world.isAirBlock(x, py, z)', item)
        self.assertIn('world.checkNoEntityCollision', item)
        self.assertIn('Protection.cantBreak(player, x, py, z)', item)
        self.assertIn('Protection.cantInteract(player, stack, x, py, z, side)', item)
        self.assertIn('BlockGardenCloche.BASE', item)
        self.assertIn('GardenClochePorts.middleOutput(getBlockMetadata(),base.facing,side)', tile)
        self.assertIn('if (!cloche.isFullCloche()) return;', renderer)
        self.assertTrue((ROOT / 'src/main/resources/assets/immersiveengineering/textures/blocks/garden_cloche_blank.png').is_file())

    def test_cloche_middle_output_port(self):
        with tempfile.TemporaryDirectory() as output:
            sources = [METAL / 'GardenClochePorts.java', ROOT / 'tests/GardenClochePortsTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str,sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClochePortsTest'], check=True)
        tile=(METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('base.isFullCloche() && base.hasIntactStructure() ? base : null',tile)
        self.assertIn('base!=null && slot>=3 && slot<7 ? base.decrStackSize(slot,amount) : null',tile)
        self.assertIn('if (isDummy() || !canModifyInventory()) return null;',tile)
        self.assertIn('base.canModifyInventory() && GardenClochePorts.middleOutput',tile)

    def test_cloche_inventory_transfer(self):
        stubs = ROOT / 'tests/cloche_stubs/net/minecraft'
        with tempfile.TemporaryDirectory() as output:
            sources = [stubs / 'item/ItemStack.java', stubs / 'inventory/IInventory.java',
                       stubs / 'inventory/ISidedInventory.java', METAL / 'AutoWorkbenchItemOutput.java',
                       ROOT / 'tests/ClocheInventoryTransferTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'ClocheInventoryTransferTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        protection = (ROOT / 'src/main/java/com/gamerforea/immersiveengineering/Protection.java').read_text()
        self.assertIn('!owner.hasOwner()', tile)
        self.assertIn('owner.canInteract(stack.copy()', tile)
        self.assertIn('transferringOutput = true', tile)
        self.assertIn('if (worldObj == null || isDummy()) return;', tile)
        self.assertIn('if (updating || transferringOutput) return;', tile)
        self.assertIn('finally { transferringOutput=false; }', tile)
        self.assertIn('world.getTileEntity(x,y,z)==target', tile)
        self.assertIn('try { exportOutput(); } catch (RuntimeException failedTransfer) { return; }', tile)
        self.assertIn('finally { updating=false; }', tile)
        self.assertIn('try { return stack.copy(); } catch (RuntimeException failed) { return null; }', tile)
        self.assertIn('if (!canModifyInventory()) throw new IllegalStateException', tile)
        self.assertIn('new FluidTankInfo[]{getWaterTank().getInfo()}', tile)
        self.assertIn('copy.setFluid(water.getFluid().copy())', tile)
        self.assertIn('AutoWorkbenchItemOutput.transfer(', tile)
        self.assertIn('worldObj.blockExists(x, y, z)', tile)
        self.assertIn('FakePlayerContainerTileEntity', protection)
        self.assertIn('fake.getProfile() != null', protection)

    def test_cloche_stacked_and_stem_rendering(self):
        renderer = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderGardenCloche.java').read_text()
        self.assertIn('drawBox(tess, plant.getIcon(2, 0), plant.getIcon(1, 0)', renderer)
        self.assertIn('GardenClocheCropSelection.builtinStem(seed, builtin) && growth > .5f', renderer)
        self.assertIn('double bottom = 1.065 + (growth-1)*section', renderer)

    def test_cloche_et_futurum_beetroot(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/compat'
        helper = (base / 'GardenClocheEtFuturum.java').read_text()
        self.assertIn('findItemStack("etfuturum","beetroot_seeds",1)', helper)
        self.assertIn('findItemStack("etfuturum","beetroot",2)', helper)
        self.assertIn('findBlock("etfuturum","beetroots")', helper)
        self.assertIn('GardenClocheRecipe.registerConcreteIfAbsent', helper)
        self.assertIn('GardenClocheEtFuturum.registerBeetroot()', (base / 'EtFuturumHelper.java').read_text())

    def test_cloche_mod_fertilizer_integration(self):
        compat = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/compat'
        forestry = (compat / 'ForestryHelper.java').read_text()
        ic2 = (compat / 'IC2Helper.java').read_text()
        self.assertIn('GameRegistry.findItemStack("Forestry", "fertilizerCompound", 1)', forestry)
        self.assertIn('GardenClocheFertilizer.registerExactIfAbsent(fertilizer, 1.5f)', forestry)
        self.assertIn('IC2Items.getItem("fertilizer")', ic2)
        self.assertIn('GardenClocheFertilizer.registerExactIfAbsent(fertilizer, 1.25f)', ic2)

    def test_cloche_fluid_fertilizer_extension(self):
        stubs = ROOT / 'tests/cloche_recipe_stubs/net/minecraftforge/fluids'
        api = ROOT / 'src/main/java/blusunrize/immersiveengineering/api/crafting/GardenClocheFluidFertilizer.java'
        with tempfile.TemporaryDirectory() as output:
            sources = [stubs / 'Fluid.java', stubs / 'FluidRegistry.java', api, ROOT / 'tests/GardenClocheFluidFertilizerTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheFluidFertilizerTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('GardenClocheFluidFertilizer.findMultiplier(nutrient.getFluid())', tile)
        self.assertIn('GardenClocheLogic.doseMultiplier(liquidMultiplier,solidMultiplier,', tile)
        self.assertIn('worldObj.markBlockForUpdate(xCoord, yCoord, zCoord)', tile)
        self.assertNotIn('new FluidStack(FluidRegistry.WATER, value)', tile)

    def test_cloche_fertilizer_extension(self):
        stubs = ROOT / 'tests/cloche_recipe_stubs/net'
        api = ROOT / 'src/main/java/blusunrize/immersiveengineering/api/crafting/GardenClocheFertilizer.java'
        with tempfile.TemporaryDirectory() as output:
            sources = [stubs / 'minecraft/item/ItemStack.java', stubs / 'minecraftforge/oredict/OreDictionary.java', api, METAL / 'GardenClocheThermalFertilizers.java', ROOT / 'tests/GardenClocheFertilizerTest.java', ROOT / 'tests/GardenClocheThermalFertilizersTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheFertilizerTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheThermalFertilizersTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('nbt.getBoolean("fertilizerBoost")', tile)
        self.assertIn('GardenClocheFertilizer.findMultiplier(stack)', tile)
        compat = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/compat/ThermalExpansionHelper.java').read_text()
        self.assertIn('GameRegistry.findItemStack("ThermalExpansion", "material", 1)', compat)
        self.assertIn('GardenClocheThermalFertilizers.register(', compat)
        mfr = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/util/compat/mfr/MFRHelper.java').read_text()
        self.assertIn('GardenClocheMFR.register()', mfr)

    def test_cloche_container_access_and_cocoa_render(self):
        stubs = ROOT / 'tests/cloche_gui_stubs'
        container = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/gui/ContainerGardenCloche.java'
        sources = list(stubs.rglob('*.java')) + [container, ROOT / 'tests/GardenClocheContainerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheContainerTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('player.worldObj == worldObj && !isDummy()', tile)
        self.assertIn('&& player.canPlayerEdit(x,y,z,face,held) && guiAccessStateValid', tile)
        self.assertIn('!Protection.cantInteract(player,held,x,y,z,face) && guiAccessStateValid', tile)
        proxy = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/CommonProxy.java').read_text()
        self.assertIn('te instanceof TileEntityGardenCloche && ((TileEntityGardenCloche)te).canAccessContainer(player)', proxy)
        content = (ROOT / 'src/main/java/blusunrize/immersiveengineering/common/IEContent.java').read_text()
        self.assertIn('GardenClocheVanillaRecipes.registerCocoa(new ItemStack(Items.dye,1,3), new ItemStack(Blocks.log,1,3), Blocks.cocoa)', content)
        render = (ROOT / 'src/main/java/blusunrize/immersiveengineering/client/render/TileRenderGardenCloche.java').read_text()
        self.assertIn('cocoa ? Math.min(2, stage)*4 : stage', render)
        self.assertIn('block==null ? null : block.getIcon(1,soil.getItemDamage())', render)

    def test_cloche_minetweaker_extension(self):
        base = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        stubs = ROOT / 'tests/mixer_mt_stubs'
        recipe_stubs = ROOT / 'tests/cloche_recipe_stubs/net'
        sources = list((ROOT / 'tests/cloche_mt_stubs').rglob('*.java')) + [
            recipe_stubs / 'minecraft/item/ItemStack.java', recipe_stubs / 'minecraftforge/oredict/OreDictionary.java',
            recipe_stubs / 'minecraftforge/fluids/Fluid.java', recipe_stubs / 'minecraftforge/fluids/FluidRegistry.java',
            stubs / 'minetweaker/api/liquid/ILiquidStack.java', stubs / 'minetweaker/IUndoableAction.java', stubs / 'minetweaker/MineTweakerAPI.java',
            stubs / 'minetweaker/api/item/IIngredient.java', stubs / 'minetweaker/api/item/IItemStack.java',
            stubs / 'stanhebben/zenscript/annotations/ZenClass.java', stubs / 'stanhebben/zenscript/annotations/ZenMethod.java',
            stubs / 'blusunrize/immersiveengineering/common/util/IELogger.java',
            base / 'api/crafting/GardenClocheRecipe.java', base / 'api/crafting/GardenClocheFertilizer.java', base / 'api/crafting/GardenClocheFluidFertilizer.java', base / 'common/util/compat/minetweaker/GardenCloche.java',
            ROOT / 'tests/GardenClocheMineTweakerTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, sources)), check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheMineTweakerTest'], check=True)
        self.assertIn('MineTweakerAPI.registerClass(GardenCloche.class)', (base / 'common/util/compat/minetweaker/MTHelper.java').read_text())

    def test_cloche_new_visual_geometry(self):
        base=ROOT/'src/main/java/blusunrize/immersiveengineering/client/render'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output,str(base/'GardenClocheRenderGeometry.java'),str(ROOT/'tests/GardenClocheRenderGeometryTest.java')],check=True)
            subprocess.run(['java','-cp',output,'GardenClocheRenderGeometryTest'],check=True)
        renderer=(base/'TileRenderGardenCloche.java').read_text()
        for style in ('BUSH','HANGING','THIN_STACK'):
            self.assertIn('RenderStyle.'+style,renderer)

    def test_railcraft_single_steel_slab(self):
        helper=ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/RailcraftSlabType.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output,str(helper),str(ROOT/'tests/RailcraftSlabTypeTest.java')],check=True)
            subprocess.run(['java','-cp',output,'RailcraftSlabTypeTest'],check=True)
        compat=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/compat/RailcraftHelper.java').read_text()
        self.assertIn('RailcraftSlabType.isSingleSteel(tile,c_isDoubleSlab,c_getBottomSlab)',compat)

    def test_safe_machine_fluid_container_fill(self):
        stubs=list((ROOT/'tests/cloche_tile_stubs').rglob('*.java'))
        sources=[METAL/'MixerDynamicFluidContainer.java',METAL/'MixerRegisteredFluidContainer.java',
                 ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/SafeFluidContainerFill.java',ROOT/'tests/SafeFluidContainerFillTest.java']
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac','-encoding','UTF-8','-d',output]+list(map(str,stubs+sources)),check=True)
            subprocess.run(['java','-cp',output,'SafeFluidContainerFillTest'],check=True)
        util=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/util/Utils.java').read_text()
        self.assertIn('SafeFluidContainerFill.fill(tank, containerIn, containerOut)',util)

    def test_cloche_recipe_extension(self):
        stubs = ROOT / 'tests/cloche_recipe_stubs/net'
        with tempfile.TemporaryDirectory() as output:
            sources = [stubs / 'minecraft/item/ItemStack.java', stubs / 'minecraft/block/Block.java',
                       stubs / 'minecraftforge/oredict/OreDictionary.java',
                       ROOT / 'src/main/java/blusunrize/immersiveengineering/api/crafting/GardenClocheRecipe.java',
                       METAL / 'GardenClocheVanillaRecipes.java', ROOT / 'tests/GardenClocheRecipeTest.java',
                       ROOT / 'tests/GardenClocheCocoaTest.java', ROOT / 'tests/GardenClocheChorusTest.java']
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + [str(p) for p in sources], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheRecipeTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheCocoaTest'], check=True)
            subprocess.run(['java', '-cp', output, 'GardenClocheChorusTest'], check=True)
        tile = (METAL / 'TileEntityGardenCloche.java').read_text()
        self.assertIn('GardenClocheRecipe.find(seed, soil)', tile)
        self.assertIn('GardenClocheRecipe.isSeed(stack)', tile)
        self.assertIn('GardenClocheRecipe.isSoil(stack)', tile)

    def test_release_notes_show_commit_table(self):
        commit = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
        with tempfile.TemporaryDirectory(dir=ROOT) as tmp:
            release = Path(tmp) / 'release-jars'
            release.mkdir()
            for kind in ('client', 'server'):
                (release / ('Immersive.Engineering-v0.7.11-' + kind + '.jar')).touch()
            env = dict(os.environ, BRANCH='arena/7b85b4be-immersive-engineering',
                       COMMIT=commit, RUN_ID='1', RUN_ATTEMPT='1')
            result = subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')],
                                    cwd=tmp, env=env, check=True, capture_output=True, text=True)
            self.assertEqual(result.stdout.strip(), 'Immersive Engineering - v0.7.11')
            notes = (release / 'RELEASE_NOTES.md').read_text()
            self.assertTrue(notes.startswith('### Внесённые изменения\n'))
            self.assertNotIn('Релиз содержит клиентскую и серверную сборки', notes)
            self.assertNotIn('В столбце «Коммит» указан коммит', notes)
            self.assertIn(' |\n\n---\n\n### Установка\n', notes)
            self.assertNotIn('**Immersive Engineering 0.7.11', notes)
            self.assertIn('[{}](https://github.com/Max-Haswell/Immersive-Engineering/commit/{})'.format(commit[:7], commit), notes)
            self.assertNotIn('Последний коммит', notes)
            self.assertIn('EventHelper', notes)
            self.assertIn('Immersive.Engineering-v0.7.11-client.jar', notes)
            self.assertIn('Immersive.Engineering-v0.7.11-server.jar', notes)
            self.assertIn('5. Удалите предыдущие версии Immersive Engineering на клиенте и сервере, если таковые имеются.', notes)
            self.assertNotIn('из соответствующих папок `mods` и перезапустите клиент и сервер', notes)
            self.assertIn('### Внесённые изменения\n\n| # | Описание изменения | Коммит |\n|---|---|---|\n', notes)
            self.assertNotIn('| Тип |', notes)
            custom = Path(tmp) / 'changes'; custom.mkdir()
            (custom / '0.7.11.md').write_text('- [Добавлено] Первое изменение.\n- [Исправлено] Второе | изменение.\n- Ограничение без категории.\n', encoding='utf-8')
            env['RELEASE_NOTES_DIR'] = str(custom)
            subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')], cwd=tmp, env=env, check=True, capture_output=True)
            curated = (release / 'RELEASE_NOTES.md').read_text()
            self.assertIn('| 1 | Первое изменение. |', curated)
            self.assertIn('| 2 | Второе &#124; изменение. |', curated)
            self.assertIn('| 3 | Ограничение без категории. |', curated)
            self.assertEqual(curated.count('/commit/' + commit), 3)
            self.assertNotIn('| Тип |', curated)
            self.assertNotIn('[Добавлено]', curated)
            self.assertNotIn('[Исправлено]', curated)
            self.assertIn(' |\n\n---\n\n### Установка\n', curated)
            self.assertNotIn('Первое изменение.<br>', curated)
            (custom / '0.7.11.md').write_text('- [Проверено]  \n', encoding='utf-8')
            empty_description = subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')], cwd=tmp, env=env, capture_output=True)
            self.assertNotEqual(empty_description.returncode, 0)
            (custom / '0.7.11.md').write_text('Не список', encoding='utf-8')
            invalid = subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')], cwd=tmp, env=env, capture_output=True)
            self.assertNotEqual(invalid.returncode, 0)
            (custom / '0.7.11.md').write_text('- [Документация](https://example.com) и `a|b`.\n', encoding='utf-8')
            subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')], cwd=tmp, env=env, check=True, capture_output=True)
            link_notes = (release / 'RELEASE_NOTES.md').read_text()
            self.assertIn('| 1 | [Документация](https://example.com) и `a&#124;b`. |', link_notes)
            (custom / '0.7.11.md').unlink()
            fallback = subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')], cwd=tmp, env=env, check=True, capture_output=True)
            self.assertIn('| 1 |', (release / 'RELEASE_NOTES.md').read_text())
            (release / 'Immersive.Engineering-v0.7.11-client.jar').rename(release / 'ImmersiveXEngineering-v0.7.11-client.jar')
            rejected = subprocess.run(['python3', str(ROOT / '.github/scripts/release_notes.py')],
                                      cwd=tmp, env=env, capture_output=True)
            self.assertNotEqual(rejected.returncode, 0)


class ArcRecyclingRegressionTests(unittest.TestCase):
    def test_empty_ore_list_does_not_kill_worker(self):
        stubs = list((ROOT / 'tests/arc_recycling_stubs').rglob('*.java'))
        handler = ROOT / 'src/main/java/blusunrize/immersiveengineering/common/crafting/ArcRecyclingThreadHandler.java'
        with tempfile.TemporaryDirectory() as output:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-d', output] + list(map(str, stubs + [handler, ROOT / 'tests/ArcRecyclingEmptyOreTest.java'])), check=True)
            subprocess.run(['java', '-cp', output, 'ArcRecyclingEmptyOreTest'], check=True)


class MultiblockPartPreviewTests(unittest.TestCase):
    def test_icons_previews_and_formed_render(self):
        java = ROOT / 'src/main/java/blusunrize/immersiveengineering'
        resources = ROOT / 'src/main/resources/assets/immersiveengineering'
        self.assertTrue((resources / 'textures/blocks/metalDeco2_sheetMetalSteel.png').is_file())
        for name in ('Mixer', 'AutoWorkbench'):
            block = (java / ('common/blocks/metal/Block'+name+'.java')).read_text()
            render = (java / ('client/render/TileRender'+name+'.java')).read_text()
            self.assertIn('setBlockTextureName("immersiveengineering:metalDeco2_sheetMetalSteel")', block)
            self.assertIn('multiblockPart.unformed', block)
            self.assertIn('renderModel(', render)
            self.assertIn('!'+('mixer' if name == 'Mixer' else 'workbench')+'.formed', render)
        proxy = (java / 'client/ClientProxy.java').read_text()
        self.assertIn('ItemRenderMultiblockPreview(true)', proxy)
        self.assertIn('ItemRenderMultiblockPreview(false)', proxy)
        content = (java / 'common/IEContent.java').read_text()
        self.assertEqual(content.count('ItemBlockMultiblockPart.class'), 2)
        for lang in ('en_US', 'ru_RU'):
            text = (resources / ('lang/'+lang+'.lang')).read_text()
            for key in ('tile.ImmersiveEngineering.mixerPart.name=', 'desc.ImmersiveEngineering.multiblockPart.help=', 'desc.ImmersiveEngineering.multiblockPart.unformed='):
                self.assertIn(key, text)


if __name__ == '__main__':
    unittest.main()
