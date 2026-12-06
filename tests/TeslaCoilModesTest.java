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
  World w=new World(); TileEntityTeslaCoil coil=new TileEntityTeslaCoil();
  coil.worldObj=w;coil.xCoord=16;coil.yCoord=64;coil.zCoord=16;w.tile=coil;
  EntityPlayer actor=new EntityPlayer();actor.worldObj=w;coil.setOwner(actor);coil.receiveEnergy(ForgeDirection.UP,30,false);
  EntityFluorescentTube near=new EntityFluorescentTube();near.worldObj=w;near.posX=17;near.posY=64;near.posZ=16;w.entities.add(near);
  EntityFluorescentTube far=new EntityFluorescentTube();far.worldObj=w;far.posX=23;far.posY=64;far.posZ=16;w.entities.add(far);
  w.powered=true;w.time=0;coil.updateEntity();check(near.pulses==1 && far.pulses==1);
  actor.distance=65;check(!coil.toggleLowPower(actor) && !coil.toggleRedstoneInverted(actor));actor.distance=0;
  Protection.deny=true;check(!coil.toggleLowPower(actor) && !coil.toggleRedstoneInverted(actor));Protection.deny=false;
  check(coil.toggleLowPower(actor) && coil.isLowPower());coil.updateEntity();check(near.pulses==2 && far.pulses==1);
  check(coil.toggleRedstoneInverted(actor) && coil.isRedstoneInverted());coil.updateEntity();check(near.pulses==2);
  w.powered=false;coil.updateEntity();check(near.pulses==3 && far.pulses==1);
  NBTTagCompound saved=new NBTTagCompound();coil.writeCustomNBT(saved,false);
  TileEntityTeslaCoil loaded=new TileEntityTeslaCoil();loaded.worldObj=w;loaded.xCoord=16;loaded.yCoord=64;loaded.zCoord=16;loaded.readCustomNBT(saved,false);w.tile=loaded;
  check(loaded.isLowPower() && loaded.isRedstoneInverted());loaded.updateEntity();check(near.pulses==4 && far.pulses==1);
  check(loaded.toggleEnergyExport(actor));loaded.updateEntity();check(near.pulses==4);
 }
}
