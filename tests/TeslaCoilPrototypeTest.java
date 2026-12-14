import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public class TeslaCoilPrototypeTest {
 static class Battery extends net.minecraft.item.Item implements cofh.api.energy.IEnergyContainerItem {
  public int receiveEnergy(net.minecraft.item.ItemStack s,int n,boolean simulate){int accepted=Math.min(n,300-s.energy);if(!simulate)s.energy+=accepted;return accepted;}
  public int extractEnergy(net.minecraft.item.ItemStack s,int n,boolean simulate){return 0;}
  public int getEnergyStored(net.minecraft.item.ItemStack s){return s.energy;}
  public int getMaxEnergyStored(net.minecraft.item.ItemStack s){return 300;}
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  // Idle visuals require an owned powered coil and a permitted, loaded endpoint.
  World idleWorld=new World();TileEntityTeslaCoil idle=new TileEntityTeslaCoil();idle.worldObj=idleWorld;idle.xCoord=16;idle.yCoord=64;idle.zCoord=16;idleWorld.tile=idle;
  idle.setOwner(new EntityPlayer());idle.receiveEnergy(ForgeDirection.UP,100,false);idle.updateEntity();
  NBTTagCompound spark=new NBTTagCompound();idle.writeCustomNBT(spark,true);check(spark.hasKey("teslaArcSequence"));
  check(Math.abs(spark.getInteger("teslaArcX"))+Math.abs(spark.getInteger("teslaArcZ"))==1024 && idle.getEnergyStored(ForgeDirection.UP)==100);
  World deniedWorld=new World();TileEntityTeslaCoil denied=new TileEntityTeslaCoil();denied.worldObj=deniedWorld;denied.xCoord=16;denied.yCoord=64;denied.zCoord=16;deniedWorld.tile=denied;
  denied.setOwner(new EntityPlayer());denied.receiveEnergy(ForgeDirection.UP,100,false);Protection.denyX=20;Protection.denyY=64;Protection.denyZ=16;
  denied.updateEntity();NBTTagCompound noSpark=new NBTTagCompound();denied.writeCustomNBT(noSpark,true);check(!noSpark.hasKey("teslaArcSequence"));Protection.denyX=Integer.MAX_VALUE;
  // A full scan window must not permanently starve later tubes.
  World largeWorld=new World();TileEntityTeslaCoil large=new TileEntityTeslaCoil();large.worldObj=largeWorld;large.xCoord=16;large.yCoord=64;large.zCoord=16;largeWorld.tile=large;large.setOwner(new EntityPlayer());large.receiveEnergy(ForgeDirection.UP,256,false);
  EntityFluorescentTube last=null;for(int i=0;i<65;i++){last=new EntityFluorescentTube();last.worldObj=largeWorld;last.posX=17;last.posY=64;last.posZ=16;largeWorld.entities.add(last);}
  large.updateEntity();check(last.pulses==0);large.updateEntity();check(last.pulses==1);
  final World w=new World(); final TileEntityTeslaCoil c=new TileEntityTeslaCoil();c.worldObj=w;c.xCoord=16;c.yCoord=64;c.zCoord=16;w.tile=c;
  final EntityFluorescentTube t=new EntityFluorescentTube();t.worldObj=w;t.posX=17;t.posY=64;t.posZ=16;w.entities.add(t);
  check(c.receiveEnergy(ForgeDirection.UP,300,true)==256 && c.getEnergyStored(ForgeDirection.UP)==0);
  check(c.receiveEnergy(ForgeDirection.UP,300,false)==256);c.updateEntity();check(t.pulses==0);
  c.setOwner(new EntityPlayer()); w.time=1;c.updateEntity();check(t.pulses==0);
  w.time=0;w.powered=false;c.updateEntity();check(t.pulses==0);w.powered=true;
  Protection.deny=true;c.updateEntity();check(t.pulses==0);Protection.deny=false;
  Protection.denyDamage=true;c.updateEntity();check(t.pulses==0);Protection.denyDamage=false;
  w.loaded=false;c.updateEntity();check(t.pulses==0);w.loaded=true;
  t.posX=26;c.updateEntity();check(t.pulses==0);t.posX=17;
  final int[] checks={0};
  Protection.interactHook=new Runnable(){public void run(){checks[0]++;w.loaded=false;}};
  check(!c.canActivate(t,false) && checks[0]==1);Protection.interactHook=null;w.loaded=true;
  checks[0]=0;Protection.interactHook=new Runnable(){public void run(){checks[0]++;t.posX=18;}};
  check(!c.canActivate(t,false) && checks[0]==1);Protection.interactHook=null;t.posX=17;
  Protection.interactHook=new Runnable(){public void run(){w.isRemote=true;}};
  check(!c.canActivate(t,false));Protection.interactHook=null;w.isRemote=false;
  t.recursive=true;c.updateEntity();check(t.pulses==1 && w.queries==4 && c.getEnergyStored(ForgeDirection.UP)==255);
  w.isRemote=true;c.updateEntity();check(t.pulses==1 && c.receiveEnergy(ForgeDirection.UP,1,false)==0);w.isRemote=false;
  NBTTagCompound saved=new NBTTagCompound();c.writeCustomNBT(saved,false);
  TileEntityTeslaCoil restored=new TileEntityTeslaCoil();restored.worldObj=w;restored.xCoord=16;restored.yCoord=64;restored.zCoord=16;restored.readCustomNBT(saved,false);w.tile=restored;
  check(restored.hasOwner() && restored.getEnergyStored(ForgeDirection.UP)==255);
  t.recursive=false;restored.updateEntity();check(t.pulses==2 && restored.getEnergyStored(ForgeDirection.UP)==254);
  saved.setInteger("Energy",-1);restored.readCustomNBT(saved,false);check(restored.getEnergyStored(ForgeDirection.UP)==0);
  check(restored.receiveEnergy(ForgeDirection.UNKNOWN,10,false)==0);
  check(restored.isEmptyForRemoval()); restored.receiveEnergy(ForgeDirection.UP,200,false); check(!restored.isEmptyForRemoval());
  EntityPlayer actor=new EntityPlayer(); actor.worldObj=w; actor.distance=65; check(!restored.toggleEnergyExport(actor)); actor.distance=0;
  Protection.deny=true; check(!restored.toggleEnergyExport(actor)); Protection.deny=false;
  actor.inventory.held=new net.minecraft.item.ItemStack(new Battery());
  check(!restored.chargeHeldItem(actor));
  check(restored.toggleEnergyExport(actor)); check(restored.receiveEnergy(ForgeDirection.UP,10,false)==0);
  Protection.deny=true;check(!restored.chargeHeldItem(actor));Protection.deny=false;
  check(restored.chargeHeldItem(actor) && actor.getHeldItem().energy==200 && restored.isEmptyForRemoval());
  check(!restored.chargeHeldItem(actor));
  check(restored.toggleEnergyExport(actor));check(restored.receiveEnergy(ForgeDirection.UP,200,false)==200);
  check(restored.toggleEnergyExport(actor));
  w.time=0;restored.updateEntity();check(t.pulses==2);
  check(restored.extractEnergy(ForgeDirection.UP,1000,true)==200 && restored.getEnergyStored(ForgeDirection.UP)==200);
  check(restored.extractEnergy(ForgeDirection.UP,1000,false)==200 && restored.isEmptyForRemoval());
  // Malicious item callbacks cannot re-enter charging or replace a changed held slot.
  check(restored.toggleEnergyExport(actor)); check(restored.receiveEnergy(ForgeDirection.UP,100,false)==100);
  check(restored.toggleEnergyExport(actor));
  final TileEntityTeslaCoil guarded=restored; final EntityPlayer guardedActor=actor;
  actor.inventory.held=new net.minecraft.item.ItemStack(new Battery() {
   public int receiveEnergy(net.minecraft.item.ItemStack stack,int n,boolean simulate) {
    if(!simulate) { check(!guarded.chargeHeldItem(guardedActor)); check(!guarded.toggleEnergyExport(guardedActor)); Protection.deny=true; }
    return super.receiveEnergy(stack,n,simulate);
   }
  });
  check(!restored.chargeHeldItem(actor) && actor.getHeldItem().energy==0 && restored.isEmptyForRemoval());
  Protection.deny=false;
  check(restored.toggleEnergyExport(actor));check(restored.receiveEnergy(ForgeDirection.UP,100,false)==100);check(restored.toggleEnergyExport(actor));
  actor.inventory.held=new net.minecraft.item.ItemStack(new Battery() {
   public int receiveEnergy(net.minecraft.item.ItemStack stack,int n,boolean simulate) {
    if(!simulate) guardedActor.getHeldItem().energy=7;
    return super.receiveEnergy(stack,n,simulate);
   }
  });
  check(!restored.chargeHeldItem(actor) && actor.getHeldItem().energy==7 && restored.isEmptyForRemoval());
  restored.writeCustomNBT(saved,false); restored.readCustomNBT(saved,false);
  check(restored.extractEnergy(ForgeDirection.UP,1,false)==0 && restored.receiveEnergy(ForgeDirection.UP,1,false)==1);
 }
}
