import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.entities.EntityTurretShot;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class GunTurretBuckshotTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Setup {
  World w=new World();TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();EntityPlayer owner=new EntityPlayer();Monster target=new Monster();
  Setup(){w.rand=new java.util.Random(){public double nextGaussian(){return 0;}};gun.worldObj=w;gun.yCoord=10;w.tile=gun;owner.worldObj=w;gun.setOwner(owner);target.worldObj=w;target.posX=4;target.posY=10;w.entities.add(target);gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,4));gun.receiveEnergy(ForgeDirection.UP,256,false);check(gun.toggleEnabled(owner));}
  void fire(){for(int i=0;i<5;i++){gun.updateEntity();w.time++;}}
  int count(){int n=0;for(Entity e:w.entities)if(e instanceof EntityTurretShot)n++;return n;}
 }
 public static void main(String[] args){
  Setup hit=new Setup();hit.fire();check(hit.count()==10 && hit.gun.getGuiEnergy()==176 && hit.gun.getStackInSlot(0).stackSize==1 && hit.gun.getStackInSlot(1).getItemDamage()==1);hit.w.tickShots();check(hit.target.attacks==10 && hit.target.damage==2 && !hit.target.bypass && hit.target.hurtResistantTime==0);
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_buckshot",.5);Setup custom=new Setup();custom.fire();custom.w.tickShots();check(custom.target.attacks==10 && custom.target.damage==.5f);blusunrize.immersiveengineering.common.Config.damage.clear();
  Setup spread=new Setup();spread.w.rand=new java.util.Random(42);spread.fire();check(spread.count()==10);double x=0;boolean different=false;for(Entity e:spread.w.entities)if(e instanceof EntityTurretShot){if(x==0)x=e.motionZ;else if(e.motionZ!=x)different=true;}check(different);spread.w.tickShots();check(spread.target.attacks<=10);
  Setup blocked=new Setup();blocked.fire();blocked.w.blocked=true;blocked.w.tickShots();check(blocked.target.attacks==0);
  Setup revoked=new Setup();revoked.fire();Protection.denyDamage=true;revoked.w.tickShots();Protection.denyDamage=false;check(revoked.target.attacks==0);
  Setup disabled=new Setup();disabled.fire();check(disabled.gun.toggleEnabled(disabled.owner));disabled.w.tickShots();check(disabled.target.attacks==0);
  Setup collateral=new Setup();collateral.fire();EntityPlayer other=new EntityPlayer();other.worldObj=collateral.w;other.posX=2;other.posY=10;other.posZ=.25;collateral.w.entities.add(other);collateral.w.tickShots();check(collateral.target.attacks==0 && other.attacks==0);
  Setup casing=new Setup();casing.gun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,1,0));casing.fire();check(casing.count()==0 && casing.gun.getGuiEnergy()==256 && casing.gun.getStackInSlot(0).stackSize==2);casing.gun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,63,1));for(int i=0;i<25;i++){casing.gun.updateEntity();casing.w.time++;}check(casing.count()==10 && casing.gun.getStackInSlot(1).stackSize==64);
  Setup resisted=new Setup();resisted.target.attackResult=false;resisted.target.hurtResistantTime=17;resisted.fire();resisted.w.tickShots();check(resisted.target.hurtResistantTime==17);
  Setup partial=new Setup();partial.w.spawnLimit=3;partial.fire();check(partial.count()==3 && partial.w.spawnAttempts==10 && partial.gun.getGuiEnergy()==176);partial.w.tickShots();check(partial.target.attacks==3);
  final Setup changed=new Setup();changed.w.spawnHook=new Runnable(){public void run(){if(changed.w.spawnAttempts==3)changed.w.powered=false;}};changed.fire();check(changed.count()==3 && changed.w.spawnAttempts==3);changed.w.tickShots();check(changed.target.attacks==0);
  Setup spawn=new Setup();spawn.w.rejectSpawn=true;spawn.fire();check(spawn.count()==0 && spawn.gun.getGuiEnergy()==176 && spawn.gun.getStackInSlot(1).getItemDamage()==1 && spawn.w.sounds==0);
 }
}
