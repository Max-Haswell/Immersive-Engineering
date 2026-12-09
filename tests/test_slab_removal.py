#!/usr/bin/env python3
"""Exercise the production slab removal method against rejected world writes."""
import pathlib, subprocess, tempfile, unittest
ROOT=pathlib.Path(__file__).resolve().parents[1]
class SlabRemovalTest(unittest.TestCase):
 def test_drops_only_after_successful_removal(self):
  source=(ROOT/'src/main/java/blusunrize/immersiveengineering/common/blocks/BlockIESlabs.java').read_text()
  method=source.split('\tpublic boolean removedByPlayer(',1)[1].split('\n\t@Override',1)[0]
  java=r'''public class SlabRemovalTest extends Parent { public boolean removedByPlayer('''+method+r'''
 static class TileEntity {} static class TileEntityIESlab extends TileEntity {int slabType=2;}
 static class ItemStack {int count,metadata; ItemStack(Object b,int n,int m){count=n;metadata=m;}}
 static class EntityItem {ItemStack item;EntityItem(World w,double x,double y,double z,ItemStack s){item=s;}}
 static class EntityPlayer {Capabilities capabilities=new Capabilities();} static class Capabilities {boolean isCreativeMode;}
 static class Rules {boolean enabled=true;boolean getGameRuleBooleanValue(String s){return enabled;}}
 static class World {boolean isRemote,allow=true,unchanged=false;Object block;TileEntity tile=new TileEntityIESlab();Rules rules=new Rules();int drops, count;TileEntity getTileEntity(int x,int y,int z){return tile;} int getBlockMetadata(int x,int y,int z){return 3;} Rules getGameRules(){return rules;} Object getBlock(int x,int y,int z){return block;} void spawnEntityInWorld(EntityItem e){drops++;count=e.item.count;}}
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){SlabRemovalTest b=new SlabRemovalTest();World w=new World();EntityPlayer p=new EntityPlayer();w.block=b;w.allow=false;check(!b.removedByPlayer(w,p,0,0,0,true));check(w.drops==0&&w.block==b);w.allow=true;w.unchanged=true;check(b.removedByPlayer(w,p,0,0,0,true));check(w.drops==0);w.unchanged=false;check(b.removedByPlayer(w,p,0,0,0,true));check(w.drops==1&&w.count==2);w.block=b;w.isRemote=true;check(b.removedByPlayer(w,p,0,0,0,true));check(w.drops==1);}
}
class Parent {boolean removedByPlayer(SlabRemovalTest.World w,SlabRemovalTest.EntityPlayer p,int x,int y,int z,boolean harvest){if(!w.allow)return false;if(!w.unchanged)w.block=null;return true;}}
'''
  with tempfile.TemporaryDirectory() as tmp:
   path=pathlib.Path(tmp)/'SlabRemovalTest.java';path.write_text(java)
   subprocess.run(['javac','-d',tmp,str(path)],check=True);subprocess.run(['java','-cp',tmp,'SlabRemovalTest'],check=True)
if __name__=='__main__':unittest.main()
