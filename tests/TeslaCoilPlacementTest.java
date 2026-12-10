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
  check(item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0) && ((TileEntityTeslaCoil)w.getTileEntity(10,20,30)).owner);
  w.isRemote=true;check(item.placeBlockAt(stack,p,w,11,20,30,1,0,0,0,0) && !((TileEntityTeslaCoil)w.getTileEntity(11,20,30)).owner);
 }
}
