import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public class GunTurretEnergyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Mob extends EntityLivingBase implements IMob {}
 static class Setup {
  World w=new World();TileEntityGunTurretPrototype t=new TileEntityGunTurretPrototype();EntityPlayer p=new EntityPlayer();Mob m=new Mob();
  Setup(){t.worldObj=w;t.yCoord=10;w.tile=t;p.worldObj=w;t.setOwner(p);m.worldObj=w;m.posX=6;m.posY=10;w.entities.add(m);t.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,2));t.receiveEnergy(ForgeDirection.UP,256,false);}
  void tick(){t.updateEntity();w.time++;}
 }
 public static void main(String[] args){
  Config.shot=120;Config.idle=10;Setup basic=new Setup();basic.tick();check(basic.t.getGuiEnergy()==256);basic.w.time=0;check(basic.t.toggleEnabled(basic.p));for(int i=0;i<5;i++)basic.tick();check(basic.t.getGuiEnergy()==86 && basic.t.getStackInSlot(1).stackSize==1);basic.w.tickShots();check(basic.m.attacks==1);
  Setup noAmmo=new Setup();noAmmo.t.setInventorySlotContents(0,null);check(noAmmo.t.toggleEnabled(noAmmo.p));noAmmo.tick();check(noAmmo.t.getGuiEnergy()==246 && noAmmo.m.attacks==0);
  noAmmo.w.powered=false;noAmmo.tick();check(noAmmo.t.getGuiEnergy()==246);noAmmo.w.powered=true;check(noAmmo.t.toggleExport(noAmmo.p));noAmmo.tick();check(noAmmo.t.getGuiEnergy()==246);
  Config.idle=9999;Setup limited=new Setup();check(limited.t.toggleEnabled(limited.p));limited.tick();check(limited.t.getGuiEnergy()==0 && limited.m.attacks==0);limited.tick();check(limited.t.getGuiEnergy()==0);
  Config.idle=-100;Config.shot=0;Setup minimum=new Setup();check(minimum.t.toggleEnabled(minimum.p));for(int i=0;i<5;i++)minimum.tick();check(minimum.t.getGuiEnergy()==255);
  Config.idle=0;Config.shot=99999;Setup maximum=new Setup();check(maximum.t.toggleEnabled(maximum.p));for(int i=0;i<6;i++)maximum.tick();check(maximum.t.getGuiEnergy()==256 && maximum.t.getGuiCharge()==0);
  Config.shot=80;Setup changed=new Setup();check(changed.t.toggleEnabled(changed.p));changed.tick();check(changed.t.getGuiCharge()==1);Config.shot=81;changed.tick();check(changed.t.getGuiCharge()==0 && changed.t.getGuiEnergy()==256 && changed.t.getStackInSlot(0).stackSize==2);
  Config.shot=80;Setup callback=new Setup();check(callback.t.toggleEnabled(callback.p));
  com.gamerforea.immersiveengineering.Protection.hook=new Runnable(){public void run(){Config.shot=90;}};
  callback.tick();com.gamerforea.immersiveengineering.Protection.hook=null;check(callback.t.getGuiCharge()==0 && callback.t.getGuiEnergy()==256 && callback.t.getStackInSlot(0).stackSize==2);
  Config.shot=80;Config.idle=0;
  Config.normalRange=5;Config.shortRange=99;Setup radius=new Setup();check(radius.t.getGuiRange()==5);check(radius.t.toggleRange(radius.p) && radius.t.getGuiRange()==5);check(radius.t.toggleEnabled(radius.p));for(int i=0;i<6;i++)radius.tick();check(radius.t.getGuiCharge()==0 && radius.t.getGuiEnergy()==256);
  Config.normalRange=99;Config.shortRange=-8;Setup clamps=new Setup();check(clamps.t.getGuiRange()==16 && clamps.t.toggleRange(clamps.p) && clamps.t.getGuiRange()==1);
  Config.normalRange=16;Config.shortRange=8;Setup altered=new Setup();check(altered.t.toggleEnabled(altered.p));altered.tick();check(altered.t.getGuiCharge()==1);Config.normalRange=7;altered.tick();check(altered.t.getGuiCharge()==0 && altered.t.getGuiEnergy()==256 && altered.t.getStackInSlot(0).stackSize==2);
  Config.normalRange=16;Setup during=new Setup();check(during.t.toggleEnabled(during.p));com.gamerforea.immersiveengineering.Protection.hook=new Runnable(){public void run(){Config.normalRange=7;}};during.tick();com.gamerforea.immersiveengineering.Protection.hook=null;check(during.t.getGuiCharge()==0 && during.t.getGuiEnergy()==256);
  Config.normalRange=16;Config.shortRange=8;
  Setup client=new Setup();client.w.isRemote=true;client.t.setClientGuiRange(5);check(client.t.getGuiRange()==5);client.t.setClientGuiRange(99);check(client.t.getGuiRange()==16);client.t.setClientGuiRange(-1);check(client.t.getGuiRange()==1);
 }
}
