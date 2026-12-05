import blusunrize.immersiveengineering.common.blocks.metal.BlockAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchDisassembly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
public class AutoWorkbenchBlockTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  BlockAutoWorkbench b=new BlockAutoWorkbench(); World w=new World(); EntityPlayer p=new EntityPlayer(); p.worldObj=w;
  TileEntityAutoWorkbench master=new TileEntityAutoWorkbench(); master.formed=true; master.pos=13; master.offset=new int[]{0,0,0}; w.putTile(0,20,0,b,master);
  TileEntityAutoWorkbench part=new TileEntityAutoWorkbench(); part.formed=true; part.pos=14; part.offset=new int[]{1,0,0}; w.putTile(1,20,0,b,part);
  check(b.createNewTileEntity(w,0) instanceof TileEntityAutoWorkbench && b.getMobilityFlag()==2 && b.getDrops(w,0,20,0,0,0).isEmpty());
  check(!b.removedByPlayer(w,p,1,20,0,true)); b.onBlockExploded(w,0,20,0,new Explosion()); check(w.getTileEntity(0,20,0)==master);
  check(b.onBlockActivated(w,1,20,0,p,0,0,0,0) && p.guiOpens==1);
  p.edit=false; check(!b.onBlockActivated(w,1,20,0,p,0,0,0,0) && p.guiOpens==1); p.edit=true;
  p.sneaking=true; check(!b.onBlockActivated(w,1,20,0,p,0,0,0,0) && AutoWorkbenchDisassembly.calls==0);
  p.held=new ItemStack(b,0); check(b.onBlockActivated(w,1,20,0,p,0,0,0,0) && AutoWorkbenchDisassembly.calls==1);
  w.isRemote=true; check(b.onBlockActivated(w,1,20,0,p,0,0,0,0) && AutoWorkbenchDisassembly.calls==1);
  w.isRemote=false; TileEntityAutoWorkbench stray=new TileEntityAutoWorkbench(); w.putTile(2,20,0,b,stray);
  check(b.removedByPlayer(w,p,2,20,0,true) && w.getTileEntity(2,20,0)==null);
 }
}
