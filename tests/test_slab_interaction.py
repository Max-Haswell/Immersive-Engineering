#!/usr/bin/env python3
"""Execute the production slab interaction against a minimal fake world."""
import pathlib, subprocess, tempfile, unittest
ROOT = pathlib.Path(__file__).resolve().parents[1]

class SlabInteractionTest(unittest.TestCase):
    def test_server_merge_checks_permissions_and_stale_state(self):
        source=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/ItemBlockIESlabs.java').read_text()
        method=source.split('\tpublic boolean onItemUse(',1)[1].split('\n\t@Override',1)[0]
        method=method.replace('com.gamerforea.immersiveengineering.Protection.', 'Protection.')
        java=r'''public class SlabInteractionTest extends Parent {
'''+r'''public boolean onItemUse('''+method+r'''
 static class Block {boolean isReplaceable(World w,int x,int y,int z){return false;} Sound stepSound=new Sound();}
 static class Blocks {static Block snow_layer=new Block(),vine=new Block(),tallgrass=new Block(),deadbush=new Block();}
 static class Sound {String func_150496_b(){return "";} float getVolume(){return 1;} float getPitch(){return 1;}}
 static class TileEntity {int xCoord,yCoord,zCoord;}
 static class TileEntityIESlab extends TileEntity {int slabType; boolean dirty; void markDirty(){dirty=true;}}
 static class ItemStack {int stackSize=1, meta=3; int getItemDamage(){return meta;} ItemStack copy(){ItemStack s=new ItemStack();s.stackSize=stackSize;s.meta=meta;return s;} static boolean areItemStacksEqual(ItemStack a,ItemStack b){return a==null?b==null:b!=null&&a.stackSize==b.stackSize&&a.meta==b.meta;}}
 static class World {boolean isRemote; Block block; TileEntityIESlab tile=new TileEntityIESlab(); boolean exists=true; int meta=3,updates; Block getBlock(int x,int y,int z){return block;} int getBlockMetadata(int x,int y,int z){return meta;} TileEntity getTileEntity(int x,int y,int z){return tile;} boolean blockExists(int x,int y,int z){return exists;} void markBlockForUpdate(int x,int y,int z){updates++;} void playSoundEffect(double x,double y,double z,String s,float v,float p){}}
 static class EntityPlayer {World worldObj; ItemStack held; boolean edit=true; double distance; double getDistanceSq(double x,double y,double z){return distance;} boolean canPlayerEdit(int x,int y,int z,int side,ItemStack s){return edit;} ItemStack getHeldItem(){return held;}}
 static class Protection {static boolean denied; static Runnable callback; static boolean cantBreak(EntityPlayer p,int x,int y,int z){if(callback!=null)callback.run();return denied;} static boolean cantInteract(EntityPlayer p,ItemStack s,int x,int y,int z,int side){return denied;}}
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  SlabInteractionTest item=new SlabInteractionTest(); World w=new World();w.block=item.field_150939_a; EntityPlayer p=new EntityPlayer();p.worldObj=w;ItemStack s=new ItemStack();p.held=s;
  Protection.denied=true;check(!item.onItemUse(s,p,w,0,0,0,1,0,0,0));check(s.stackSize==1&&w.tile.slabType==0);
  Protection.denied=false;Protection.callback=()->w.tile.slabType=1;check(!item.onItemUse(s,p,w,0,0,0,1,0,0,0));check(s.stackSize==1&&w.updates==0);
  Protection.callback=null;w.tile.slabType=0;w.isRemote=true;check(item.onItemUse(s,p,w,0,0,0,1,0,0,0));check(s.stackSize==1&&w.tile.slabType==0);
  w.isRemote=false;check(item.onItemUse(s,p,w,0,0,0,1,0,0,0));check(s.stackSize==0&&w.tile.slabType==2&&w.tile.dirty&&w.updates==1);
 }
}
class Parent {SlabInteractionTest.Block field_150939_a=new SlabInteractionTest.Block(); boolean onItemUse(SlabInteractionTest.ItemStack s,SlabInteractionTest.EntityPlayer p,SlabInteractionTest.World w,int x,int y,int z,int side,float a,float b,float c){return false;}}
'''
        with tempfile.TemporaryDirectory() as tmp:
            path=pathlib.Path(tmp)/'SlabInteractionTest.java';path.write_text(java)
            subprocess.run(['javac','-d',tmp,str(path)],check=True)
            subprocess.run(['java','-cp',tmp,'SlabInteractionTest'],check=True)
if __name__=='__main__': unittest.main()
