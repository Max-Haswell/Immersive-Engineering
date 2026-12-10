import blusunrize.immersiveengineering.common.Config;
import com.gamerforea.immersiveengineering.Protection;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public class TeslaCoilConfigTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Mob extends EntityLivingBase implements IMob {}
 static void energy(TileEntityTeslaCoil c,int value){while(value>0){int n=c.receiveEnergy(ForgeDirection.UP,value,false);check(n>0);value-=n;}}
 public static void main(String[] args){
  World w=new World();TileEntityTeslaCoil c=new TileEntityTeslaCoil();c.worldObj=w;c.xCoord=16;c.yCoord=64;c.zCoord=16;w.tile=c;
  EntityPlayer owner=new EntityPlayer();owner.worldObj=w;c.setOwner(owner);Mob mob=new Mob();mob.worldObj=w;mob.posX=17;mob.posY=64;mob.posZ=16;w.entities.add(mob);
  Config.field=200;energy(c,199);c.updateEntity();check(c.getEnergyStored(ForgeDirection.UP)==199 && w.queries==0);
  energy(c,101);c.updateEntity();check(c.getEnergyStored(ForgeDirection.UP)==100 && mob.attacks==0);
  check(c.toggleLowPower(owner));c.updateEntity();check(c.getEnergyStored(ForgeDirection.UP)==0);
  check(c.toggleLowPower(owner));Config.field=0;Config.shock=100;Config.damage=7.5;energy(c,100);check(c.toggleHostileMode(owner));c.updateEntity();
  check(c.getEnergyStored(ForgeDirection.UP)==0 && mob.attacks==1 && mob.damage==7.5f);
  Config.damage=0;energy(c,100);c.updateEntity();check(c.getEnergyStored(ForgeDirection.UP)==100 && mob.attacks==1);
  Config.damage=Double.NaN;c.updateEntity();check(mob.attacks==2 && mob.damage==6f);
  Config.shock=200;Config.damage=9999;check(c.toggleLowPower(owner));energy(c,100);c.updateEntity();check(mob.attacks==3 && mob.damage==2048f && c.getEnergyStored(ForgeDirection.UP)==0);
  check(c.toggleLowPower(owner)); Config.field=0;Config.shock=100;Config.damage=6;energy(c,100);
  final int[] interactions={0}; Protection.interactHook=new Runnable(){public void run(){if(++interactions[0]==2)Config.shock=101;}};
  c.updateEntity();Protection.interactHook=null;check(mob.attacks==3 && c.getEnergyStored(ForgeDirection.UP)==100);
  Config.shock=100;w.updateHook=new Runnable(){public void run(){Config.damage=8;}};
  c.updateEntity();w.updateHook=null;check(mob.attacks==3 && c.getEnergyStored(ForgeDirection.UP)==0);
  Config.damage=6;energy(c,100);
  Config.field=200;w.powered=false;c.updateEntity();check(c.getEnergyStored(ForgeDirection.UP)==100);w.powered=true;
  Protection.deny=true;c.updateEntity();Protection.deny=false;check(c.getEnergyStored(ForgeDirection.UP)==100);
  Config.field=0;Config.shock=512;Config.damage=6;
 }
}
