import blusunrize.immersiveengineering.common.blocks.metal.BlockTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.ItemBlockTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
public class TeslaCoilPlacementTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class TestWorld extends World {
  public boolean setBlock(int x,int y,int z,Block block,int meta,int flags){
   if(!super.setBlock(x,y,z,block,meta,flags)) return false;
   if(block instanceof BlockTeslaCoil) putTile(x,y,z,block,meta,new TileEntityTeslaCoil()); return true;
  }
 }
 public static void main(String[] args){
  BlockTeslaCoil block=new BlockTeslaCoil();ItemBlockTeslaCoil item=new ItemBlockTeslaCoil(block);ItemStack stack=new ItemStack(block,0);
  TestWorld w=new TestWorld();EntityPlayer p=new EntityPlayer();p.worldObj=w;p.held=stack;
  Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0) && w.setCalls==0);Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  p.isDead=true;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.isDead=false;
  p.inventory.currentItem=9;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.inventory.currentItem=0;
  Protection.hook=new Runnable(){public void run(){p.capabilities.isCreativeMode=true;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;p.capabilities.isCreativeMode=false;
  Protection.hook=new Runnable(){public void run(){p.isDead=true;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;p.isDead=false;
  p.distance=65;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.distance=0;
  p.edit=false;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.edit=true;
  w.unloaded.add(World.key(10,20,30));check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));w.unloaded.clear();
  p.worldObj=new World();check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.worldObj=w;
  check(!item.placeBlockAt(stack,p,w,10,256,30,1,0,0,0,0));
  Protection.hook=new Runnable(){public void run(){stack.stackSize=2;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;stack.stackSize=1;
  Protection.hook=new Runnable(){public void run(){p.distance=65;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;p.distance=0;
  Protection.hook=new Runnable(){public void run(){w.unloaded.add(World.key(10,20,30));}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;w.unloaded.clear();
  final int[] visits={0};Protection.hook=new Runnable(){public void run(){visits[0]++;p.inventory.currentItem++;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0) && visits[0]==1);Protection.hook=null;p.inventory.currentItem=0;
  // A protection callback must not recursively place another machine for free.
  final int[] nestedCalls={0};final boolean[] nestedAllowed={false};
  Protection.hook=new Runnable(){public void run(){nestedCalls[0]++;nestedAllowed[0]|=item.placeBlockAt(stack,p,w,12,20,30,1,0,0,0,0);}};
  int placementBefore=w.setCalls;
  check(item.placeBlockAt(stack,p,w,11,20,30,1,0,0,0,0));
  check(nestedCalls[0]>0 && !nestedAllowed[0] && w.setCalls==placementBefore+1 && w.getTileEntity(12,20,30)==null);
  Protection.hook=null;final boolean[] writeReentry={false};
  w.hookOnSet=w.setCalls+1;w.onSet=new Runnable(){public void run(){writeReentry[0]=item.placeBlockAt(stack,p,w,18,20,30,1,0,0,0,0);}};
  check(item.placeBlockAt(stack,p,w,13,20,30,1,0,0,0,0) && !writeReentry[0] && w.getTileEntity(18,20,30)==null);
  w.hookOnSet=-1;w.onSet=null;
  Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(!item.placeBlockAt(stack,p,w,15,20,30,1,0,0,0,0));Protection.hook=null;
  check(item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0) && ((TileEntityTeslaCoil)w.getTileEntity(10,20,30)).owner);
  w.isRemote=true;check(item.placeBlockAt(stack,p,w,14,20,30,1,0,0,0,0) && !((TileEntityTeslaCoil)w.getTileEntity(14,20,30)).owner);
 }
}
