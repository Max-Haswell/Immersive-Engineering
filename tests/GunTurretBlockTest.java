import blusunrize.immersiveengineering.common.blocks.metal.*;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
public class GunTurretBlockTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class TestWorld extends World {
  public boolean setBlock(int x,int y,int z,Block block,int meta,int flags){
   if(!super.setBlock(x,y,z,block,meta,flags))return false;
   if(block instanceof BlockGunTurretPrototype)putTile(x,y,z,block,meta,new TileEntityGunTurretPrototype());return true;
  }
 }
 public static void main(String[] args){
  BlockGunTurretPrototype b=new BlockGunTurretPrototype(); ItemBlockGunTurretPrototype item=new ItemBlockGunTurretPrototype(b);
  TestWorld w=new TestWorld();EntityPlayer p=new EntityPlayer();p.worldObj=w;ItemStack stack=new ItemStack(b,0);p.held=stack;
  check(b.getRenderType()==-1 && !b.isOpaqueCube() && !b.renderAsNormalBlock() && b.getMobilityFlag()==2 && b.isSideSolid(null,0,0,0,net.minecraftforge.common.util.ForgeDirection.UP) && !b.isSideSolid(null,0,0,0,net.minecraftforge.common.util.ForgeDirection.UNKNOWN));
  Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  p.isDead=true;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.isDead=false;
  p.inventory.currentItem=9;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.inventory.currentItem=0;
  Protection.hook=new Runnable(){public void run(){p.capabilities.isCreativeMode=true;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;p.capabilities.isCreativeMode=false;
  Protection.hook=new Runnable(){public void run(){p.isDead=true;}};
  check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));Protection.hook=null;p.isDead=false;
  p.distance=65;check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));p.distance=0;
  w.unloaded.add(World.key(10,20,30));check(!item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));w.unloaded.clear();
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
  check(item.placeBlockAt(stack,p,w,10,20,30,1,0,0,0,0));
  TileEntityGunTurretPrototype t=(TileEntityGunTurretPrototype)w.getTileEntity(10,20,30);check(t.owner);
  t.empty=false;check(!b.removedByPlayer(w,p,10,20,30,true));b.onBlockExploded(w,10,20,30,new Explosion());check(w.getTileEntity(10,20,30)==t);
  p.sneaking=true;p.held=new ItemStack(b,0);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.exports==1);
  blusunrize.immersiveengineering.common.util.Utils.hammer=false;p.held=new ItemStack(net.minecraft.init.Items.redstone);
  check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.toggles==1);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.toggles==1);w.isRemote=false;
  p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,3);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0));p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,4);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0));p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,7);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0));p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,9);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0));p.held=new ItemStack(net.minecraft.init.Items.redstone);
  for(int meta:new int[]{2,3,4,6,7,8,9}){int before=t.exchanges;p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,meta);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.exchanges==before+1);}
  int exchanges=t.exchanges;p.held=new ItemStack(blusunrize.immersiveengineering.common.IEContent.itemBullet,1,5);check(!b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.exchanges==exchanges);
  p.held=new ItemStack(net.minecraft.init.Items.redstone);
  p.sneaking=false;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.inversions==1);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && t.inversions==1);w.isRemote=false;

  p.held=null;p.edit=false;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && p.guiOpens==0);
  p.edit=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && p.guiOpens==1);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && p.guiOpens==1);w.isRemote=false;
  t.empty=true;Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  // A linked or unrecognized reserved tag is not an old single-block machine.
  t.linked=true;check(!b.removedByPlayer(w,p,10,20,30,true));b.onBlockExploded(w,10,20,30,new Explosion());
  check(w.getTileEntity(10,20,30)==t);t.linked=false;
  p.isDead=true;check(!b.removedByPlayer(w,p,10,20,30,true));p.isDead=false;
  p.inventory.currentItem=9;check(!b.removedByPlayer(w,p,10,20,30,true));p.inventory.currentItem=0;
  Protection.hook=new Runnable(){public void run(){p.capabilities.isCreativeMode=true;}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;p.capabilities.isCreativeMode=false;
  Protection.hook=new Runnable(){public void run(){p.isDead=true;}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;p.isDead=false;
  Protection.hook=new Runnable(){public void run(){t.linked=true;}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;t.linked=false;
  // The legacy break guard and paired placement policy share one reentry lock.
  final TwoBlockPlacementTransaction paired=new TwoBlockPlacementTransaction();final int[] callbacks={0};
  final TwoBlockPlacementTransaction.Operations attempt=new TwoBlockPlacementTransaction.Operations(){
   public boolean valid(int mask){callbacks[0]++;return true;}
   public boolean permitted(int part){return true;}public boolean place(int part){return true;}
   public boolean finish(){return true;}public boolean rollback(int part){return true;}
  };
  Protection.hook=new Runnable(){public void run(){check(paired.place(attempt)==TwoBlockPlacementTransaction.Result.REJECTED);}};
  // Deny after the callback so this test retains the block.
  Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!b.removedByPlayer(w,p,10,20,30,true) && callbacks[0]==0);
  Protection.hook=null;Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  TwoBlockPlacementTransaction.Operations reverse=new TwoBlockPlacementTransaction.Operations(){
   public boolean valid(int mask){return true;}
   public boolean permitted(int part){check(!b.removedByPlayer(w,p,10,20,30,true));b.onBlockExploded(w,10,20,30,new Explosion());return false;}
   public boolean place(int part){throw new AssertionError();}public boolean finish(){return false;}public boolean rollback(int part){return false;}
  };
  check(paired.place(reverse)==TwoBlockPlacementTransaction.Result.REJECTED && w.getTileEntity(10,20,30)==t);
  final TileEntityGunTurretPrototype checked=t; Protection.hook=new Runnable(){public void run(){checked.empty=false;}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;t.empty=true;
  Protection.hook=new Runnable(){public void run(){w.unloaded.add(World.key(10,20,30));}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;w.unloaded.clear();
  final int[] checks={0};Protection.hook=new Runnable(){public void run(){checks[0]++;p.inventory.currentItem++;}};
  check(!b.removedByPlayer(w,p,10,20,30,true) && checks[0]==1);Protection.hook=null;p.inventory.currentItem=0;
  // A protection callback cannot explode the same machine during player removal.
  final boolean[] nestedRemove={false},nestedPlace={false};
  final blusunrize.immersiveengineering.common.blocks.metal.ItemBlockGunTurretPrototype nestedItem=new blusunrize.immersiveengineering.common.blocks.metal.ItemBlockGunTurretPrototype(b);
  Protection.hook=new Runnable(){public void run(){
   b.onBlockExploded(w,10,20,30,new Explosion());
   nestedRemove[0]|=b.removedByPlayer(w,p,10,20,30,true);
   nestedPlace[0]|=nestedItem.placeBlockAt(p.getHeldItem(),p,w,19,20,30,1,0,0,0,0);
  }};
  check(b.removedByPlayer(w,p,10,20,30,true) && !nestedRemove[0] && !nestedPlace[0] && w.getTileEntity(19,20,30)==null);
  Protection.hook=null;
  // Outside a guarded operation an empty prototype can still be destroyed by an explosion.
  TileEntityGunTurretPrototype fresh=new TileEntityGunTurretPrototype();w.putTile(30,20,30,b,fresh);
  b.onBlockExploded(w,30,20,30,new Explosion());check(w.getTileEntity(30,20,30)==null);
  final TileEntityGunTurretPrototype original=new TileEntityGunTurretPrototype(),replacement=new TileEntityGunTurretPrototype();replacement.empty=false;
  w.putTile(31,20,30,b,original);
  w.onGetTile=new Runnable(){public void run(){w.onGetTile=null;w.putTile(31,20,30,b,replacement);}};
  b.onBlockExploded(w,31,20,30,new Explosion());check(w.getTileEntity(31,20,30)==replacement);
  w.onGetTile=new Runnable(){public void run(){w.onGetTile=null;w.unloaded.add(World.key(31,20,30));}};
  replacement.empty=true;b.onBlockExploded(w,31,20,30,new Explosion());w.unloaded.clear();check(w.getTileEntity(31,20,30)==replacement);
  b.onBlockExploded(w,31,20,30,new Explosion());check(w.getTileEntity(31,20,30)==null);
  w.putTile(32,20,30,b,new TileEntityGunTurretPrototype());w.onGetTile=new Runnable(){public void run(){throw new IllegalStateException();}};
  try{b.onBlockExploded(w,32,20,30,new Explosion());throw new AssertionError();}catch(IllegalStateException expected){}
  w.onGetTile=null;b.onBlockExploded(w,32,20,30,new Explosion());check(w.getTileEntity(32,20,30)==null);
 }
}
