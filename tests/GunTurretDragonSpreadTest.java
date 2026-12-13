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

public class GunTurretDragonSpreadTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Setup {
  World w=new World(); TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype(); EntityPlayer owner=new EntityPlayer(); Monster target=new Monster();
  Setup(double x){w.rand=new java.util.Random(){public double nextGaussian(){return 0;}};gun.worldObj=w;gun.yCoord=10;w.tile=gun;owner.worldObj=w;gun.setOwner(owner);target.worldObj=w;target.posX=x;target.posY=10;w.entities.add(target);gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,6));gun.receiveEnergy(ForgeDirection.UP,256,false);check(gun.toggleEnabled(owner));}
  void fire(){for(int i=0;i<5;i++){gun.updateEntity();w.time++;}}
  int count(){int n=0;for(Entity e:w.entities)if(e instanceof EntityTurretShot)n++;return n;}
 }
 public static void main(String[] args){
  Setup hit=new Setup(4);hit.fire();check(hit.count()==30 && hit.gun.getGuiEnergy()==176 && hit.gun.getStackInSlot(0).stackSize==1 && hit.gun.getStackInSlot(1).getItemDamage()==1);hit.w.tickShots();check(hit.target.attacks==30 && hit.target.fireSeconds==3 && hit.target.hurtResistantTime==0);
  Setup spread=new Setup(4);spread.w.rand=new java.util.Random(42);spread.fire();double first=0;boolean distinct=false;int n=0;for(Entity e:spread.w.entities)if(e instanceof EntityTurretShot){if(n++==0)first=e.motionZ;else if(e.motionZ!=first)distinct=true;}check(n==30 && distinct);
  Setup far=new Setup(15);far.fire();check(far.count()==30);far.w.tickShots();check(far.target.attacks==0);
  Setup blocked=new Setup(4);blocked.fire();blocked.w.blocked=true;blocked.w.tickShots();check(blocked.target.attacks==0);
  Setup denied=new Setup(4);denied.fire();Protection.denyDamage=true;denied.w.tickShots();Protection.denyDamage=false;check(denied.target.attacks==0 && denied.target.fireSeconds==0);
  Setup disabled=new Setup(4);disabled.fire();check(disabled.gun.toggleEnabled(disabled.owner));disabled.w.tickShots();check(disabled.target.attacks==0);
  Setup partial=new Setup(4);partial.w.spawnLimit=3;partial.fire();check(partial.count()==3 && partial.w.spawnAttempts==30 && partial.gun.getGuiEnergy()==176);partial.w.tickShots();check(partial.target.attacks==3);
  Setup rejected=new Setup(4);rejected.w.rejectSpawn=true;rejected.fire();check(rejected.count()==0 && rejected.w.spawnAttempts==30 && rejected.w.sounds==0);
  final Setup changed=new Setup(4);changed.w.spawnHook=new Runnable(){public void run(){if(changed.w.spawnAttempts==3)changed.w.powered=false;}};changed.fire();check(changed.count()==3 && changed.w.spawnAttempts==3);changed.w.tickShots();check(changed.target.attacks==0);
  Setup bystander=new Setup(4);bystander.fire();EntityPlayer p=new EntityPlayer();p.worldObj=bystander.w;p.posX=2;p.posY=10;p.posZ=.25;bystander.w.entities.add(p);bystander.w.tickShots();check(p.attacks==0 && bystander.target.attacks==0);
 }
}
