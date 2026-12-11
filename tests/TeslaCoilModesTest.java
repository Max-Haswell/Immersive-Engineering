import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TeslaCoilModesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  final World w=new World(); final TileEntityTeslaCoil coil=new TileEntityTeslaCoil();
  coil.worldObj=w;coil.xCoord=16;coil.yCoord=64;coil.zCoord=16;w.tile=coil;
  final EntityPlayer actor=new EntityPlayer();actor.worldObj=w;coil.setOwner(actor);int ownerAssignments=Protection.ownerAssignments;coil.setOwner(new EntityPlayer());check(Protection.ownerAssignments==ownerAssignments);coil.receiveEnergy(ForgeDirection.UP,30,false);
  final EntityFluorescentTube near=new EntityFluorescentTube();near.worldObj=w;near.posX=17;near.posY=64;near.posZ=16;w.entities.add(near);
  final EntityFluorescentTube far=new EntityFluorescentTube();far.worldObj=w;far.posX=23;far.posY=64;far.posZ=16;w.entities.add(far);
  final boolean[] guarded={false};
  Protection.interactHook=new Runnable(){public void run(){
   check(!coil.toggleLowPower(actor) && !coil.toggleEnergyExport(actor));
   int dirty=coil.dirty;coil.setOwner(actor);check(coil.dirty==dirty);
   boolean a=false,b=false;try{coil.readCustomNBT(new NBTTagCompound(),false);}catch(IllegalStateException expected){a=true;}
   try{coil.readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){b=true;}check(a && b);guarded[0]=true;
  }};
  w.powered=true;w.time=0;coil.updateEntity();Protection.interactHook=null;check(guarded[0] && near.pulses==1 && far.pulses==1);
  final boolean[] toggleGuard={false};Protection.interactHook=new Runnable(){public void run(){toggleGuard[0]=true;check(!coil.toggleLowPower(actor));}};
  check(coil.toggleLowPower(actor) && toggleGuard[0]);Protection.interactHook=null;check(coil.toggleLowPower(actor));
  actor.distance=65;check(!coil.toggleLowPower(actor) && !coil.toggleRedstoneInverted(actor));
  actor.distance=Double.NaN;check(!coil.toggleLowPower(actor));actor.distance=0;
  Protection.interactHook=new Runnable(){public void run(){actor.inventory.currentItem++;}};
  check(!coil.toggleLowPower(actor));Protection.interactHook=null;actor.inventory.currentItem=0;
  final int queries=w.queries, pulses=near.pulses;
  Protection.interactHook=new Runnable(){public void run(){w.powered=false;}};
  coil.updateEntity();Protection.interactHook=null;check(w.queries==queries && near.pulses==pulses);w.powered=true;
  near.hitHook=new Runnable(){public void run(){w.loaded=false;}};
  int farBefore=far.pulses;coil.updateEntity();near.hitHook=null;check(far.pulses==farBefore);w.loaded=true;
  final int pulsesAfter=near.pulses;
  w.queryHook=new Runnable(){public void run(){w.loaded=false;}};
  coil.updateEntity();w.queryHook=null;check(near.pulses==pulsesAfter);w.loaded=true;
  Protection.deny=true;check(!coil.toggleLowPower(actor) && !coil.toggleRedstoneInverted(actor));Protection.deny=false;
  check(coil.toggleLowPower(actor) && coil.isLowPower());coil.updateEntity();check(near.pulses==3 && far.pulses==1);
  check(coil.toggleRedstoneInverted(actor) && coil.isRedstoneInverted());coil.updateEntity();check(near.pulses==3);
  w.powered=false;coil.updateEntity();check(near.pulses==4 && far.pulses==1);
  NBTTagCompound saved=new NBTTagCompound();coil.writeCustomNBT(saved,false);
  TileEntityTeslaCoil loaded=new TileEntityTeslaCoil();loaded.worldObj=w;loaded.xCoord=16;loaded.yCoord=64;loaded.zCoord=16;loaded.readCustomNBT(saved,false);w.tile=loaded;
  check(loaded.isLowPower() && loaded.isRedstoneInverted());loaded.updateEntity();check(near.pulses==5 && far.pulses==1);
  check(loaded.toggleEnergyExport(actor));loaded.updateEntity();check(near.pulses==5);
 }
}
