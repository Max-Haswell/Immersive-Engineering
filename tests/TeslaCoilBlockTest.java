import blusunrize.immersiveengineering.common.blocks.metal.BlockTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
public class TeslaCoilBlockTest {
 static class Battery extends net.minecraft.item.Item implements cofh.api.energy.IEnergyContainerItem {
  Battery(){super(null);} public int receiveEnergy(ItemStack s,int n,boolean b){return 0;}
  public int extractEnergy(ItemStack s,int n,boolean b){return 0;}
  public int getEnergyStored(ItemStack s){return 0;} public int getMaxEnergyStored(ItemStack s){return 0;}
 }
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  BlockTeslaCoil b=new BlockTeslaCoil();World w=new World();EntityPlayer p=new EntityPlayer();p.worldObj=w;
  TileEntityTeslaCoil c=new TileEntityTeslaCoil();w.putTile(10,20,30,b,c);
  java.util.List<String> tooltip=new java.util.ArrayList<String>();
  new blusunrize.immersiveengineering.common.blocks.metal.ItemBlockTeslaCoil(b).addInformation(new ItemStack(b,0),p,tooltip,false);
  check(tooltip.size()==3 && tooltip.get(1).endsWith("helpHostile"));
  check(b.createNewTileEntity(w,0) instanceof TileEntityTeslaCoil && b.getMobilityFlag()==2 && b.getRenderType()==-1 && !b.isOpaqueCube() && !b.renderAsNormalBlock());
  check(b.isSideSolid(null,10,20,30,net.minecraftforge.common.util.ForgeDirection.UP));
  check(!b.isSideSolid(null,10,20,30,net.minecraftforge.common.util.ForgeDirection.UNKNOWN));
  c.empty=false;check(!b.removedByPlayer(w,p,10,20,30,true)); b.onBlockExploded(w,10,20,30,new Explosion());check(w.getTileEntity(10,20,30)==c);
  check(!b.onBlockActivated(w,10,20,30,p,1,0,0,0));
  p.held=new ItemStack(b,0); check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.redstoneToggles==1);
  p.sneaking=true;
  check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.toggles==1);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.toggles==1);w.isRemote=false;
  blusunrize.immersiveengineering.common.util.Utils.hammer=false;p.held=new ItemStack(new Battery());
  check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.charges==1);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.charges==1);w.isRemote=false;
  p.held=null;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.lowToggles==1);
  p.held=new ItemStack(net.minecraft.init.Items.redstone);check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.hostileToggles==1 && c.hostile);
  w.isRemote=true;check(b.onBlockActivated(w,10,20,30,p,1,0,0,0) && c.hostileToggles==1);w.isRemote=false;

  // Stale client RF must not prevent sending the break attempt to the server.
  World client=new World();client.isRemote=true;TileEntityTeslaCoil stale=new TileEntityTeslaCoil();stale.empty=false;client.putTile(10,20,30,b,stale);
  check(b.removedByPlayer(client,p,10,20,30,true));
  c.empty=true;Protection.blockedX=10;Protection.blockedY=20;Protection.blockedZ=30;
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.blockedX=Protection.blockedY=Protection.blockedZ=999;
  p.distance=65;check(!b.removedByPlayer(w,p,10,20,30,true));p.distance=0;
  final TileEntityTeslaCoil checked=c; Protection.hook=new Runnable(){public void run(){checked.empty=false;}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;c.empty=true;
  Protection.hook=new Runnable(){public void run(){w.unloaded.add(World.key(10,20,30));}};
  check(!b.removedByPlayer(w,p,10,20,30,true));Protection.hook=null;w.unloaded.clear();
  final int[] checks={0};Protection.hook=new Runnable(){public void run(){checks[0]++;p.inventory.currentItem++;}};
  check(!b.removedByPlayer(w,p,10,20,30,true) && checks[0]==1);Protection.hook=null;p.inventory.currentItem=0;
  // A protection callback cannot explode the same machine during player removal.
  final boolean[] nestedRemove={false},nestedPlace={false};
  final blusunrize.immersiveengineering.common.blocks.metal.ItemBlockTeslaCoil nestedItem=new blusunrize.immersiveengineering.common.blocks.metal.ItemBlockTeslaCoil(b);
  Protection.hook=new Runnable(){public void run(){
   b.onBlockExploded(w,10,20,30,new Explosion());
   nestedRemove[0]|=b.removedByPlayer(w,p,10,20,30,true);
   nestedPlace[0]|=nestedItem.placeBlockAt(p.getHeldItem(),p,w,19,20,30,1,0,0,0,0);
  }};
  check(b.removedByPlayer(w,p,10,20,30,true) && !nestedRemove[0] && !nestedPlace[0] && w.getTileEntity(19,20,30)==null);
  Protection.hook=null;
  // Outside a guarded operation an empty prototype can still be destroyed by an explosion.
  TileEntityTeslaCoil fresh=new TileEntityTeslaCoil();w.putTile(30,20,30,b,fresh);
  b.onBlockExploded(w,30,20,30,new Explosion());check(w.getTileEntity(30,20,30)==null);
  final TileEntityTeslaCoil original=new TileEntityTeslaCoil(),replacement=new TileEntityTeslaCoil();replacement.empty=false;
  w.putTile(31,20,30,b,original);
  w.onGetTile=new Runnable(){public void run(){w.onGetTile=null;w.putTile(31,20,30,b,replacement);}};
  b.onBlockExploded(w,31,20,30,new Explosion());check(w.getTileEntity(31,20,30)==replacement);
  w.onGetTile=new Runnable(){public void run(){w.onGetTile=null;w.unloaded.add(World.key(31,20,30));}};
  replacement.empty=true;b.onBlockExploded(w,31,20,30,new Explosion());w.unloaded.clear();check(w.getTileEntity(31,20,30)==replacement);
  b.onBlockExploded(w,31,20,30,new Explosion());check(w.getTileEntity(31,20,30)==null);
  w.putTile(32,20,30,b,new TileEntityTeslaCoil());w.onGetTile=new Runnable(){public void run(){throw new IllegalStateException();}};
  try{b.onBlockExploded(w,32,20,30,new Explosion());throw new AssertionError();}catch(IllegalStateException expected){}
  w.onGetTile=null;b.onBlockExploded(w,32,20,30,new Explosion());check(w.getTileEntity(32,20,30)==null);
 }
}
