import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacerSearch.Pos;
import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacerWorldCheck;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
public class FluidPlacerWorldCheckTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  final World world=new World();final TileEntity tile=new TileEntity();tile.worldObj=world;tile.yCoord=50;world.tile=tile;
  final Protection.TileOwner owner=new Protection.TileOwner(tile);EntityPlayer player=new EntityPlayer();player.worldObj=world;
  final Pos p=new Pos(1,50,0);check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));
  owner.setRealPlayer(player);check(FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,new Pos(0,50,0),8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,new Pos(8,50,0),8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,new Pos(1,51,0),8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,new Pos(6,56,0),8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,new Pos(Integer.MIN_VALUE,50,Integer.MAX_VALUE),8));
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,0) && !FluidPlacerWorldCheck.canTarget(world,tile,owner,p,65));
  world.isRemote=true;check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));world.isRemote=false;
  world.loaded=false;check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));world.loaded=true;
  world.air=false;check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));world.air=true;
  Protection.deny=true;check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.deny=false;
  Protection.interactHook=new Runnable(){public void run(){throw new IllegalStateException("failed protection");}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.interactHook=null;check(FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));
  final int[] calls={0};
  Protection.interactHook=new Runnable(){public void run(){calls[0]++;world.loaded=false;}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8) && calls[0]==1);Protection.interactHook=null;world.loaded=true;
  final int[] ownerCalls={0};final EntityPlayer replacement=new EntityPlayer();replacement.worldObj=world;
  Protection.interactHook=new Runnable(){public void run(){ownerCalls[0]++;owner.setRealPlayer(replacement);}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8) && ownerCalls[0]==1);Protection.interactHook=null;owner.setRealPlayer(player);
  Protection.interactHook=new Runnable(){public void run(){world.isRemote=true;}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.interactHook=null;world.isRemote=false;
  Protection.interactHook=new Runnable(){public void run(){world.air=false;}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.interactHook=null;world.air=true;
  Protection.interactHook=new Runnable(){public void run(){tile.xCoord=100;}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.interactHook=null;tile.xCoord=0;
  Protection.interactHook=new Runnable(){public void run(){world.tile=null;}};
  check(!FluidPlacerWorldCheck.canTarget(world,tile,owner,p,8));Protection.interactHook=null;
 }
}
