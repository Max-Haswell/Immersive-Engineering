import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.Config;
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
public class GunTurretWolfpackTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Setup {
  World w=new World();TileEntityGunTurretPrototype t=new TileEntityGunTurretPrototype();EntityPlayer p=new EntityPlayer();Monster m=new Monster();
  Setup(){t.worldObj=w;t.yCoord=10;w.tile=t;p.worldObj=w;t.setOwner(p);m.worldObj=w;m.posX=8;m.posY=10;w.entities.add(m);t.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,8));t.receiveEnergy(ForgeDirection.UP,256,false);check(t.toggleEnabled(p));}
  EntityTurretShot fire(){for(int i=0;i<5;i++){t.updateEntity();w.time++;}check(t.getGuiEnergy()==176 && t.getStackInSlot(0).stackSize==1 && t.getStackInSlot(1).getItemDamage()==0);for(Entity e:w.entities)if(e instanceof EntityTurretShot)return (EntityTurretShot)e;throw new AssertionError("No shot");}
  void finish(EntityTurretShot shot){for(int i=0;i<30&&!shot.isDead;i++)shot.onUpdate();check(shot.isDead);}
  int parts(){int n=0;for(Entity e:w.entities)if(e instanceof EntityTurretShot && ((EntityTurretShot)e).isWolfpackFragment()&&!e.isDead)n++;return n;}
 }
 public static void main(String[] args){
  Setup hit=new Setup();EntityTurretShot s=hit.fire();hit.finish(s);check(hit.m.attacks==1 && hit.m.damage==4 && hit.parts()==6);hit.w.tickShots();check(hit.m.attacks>1 && hit.m.attacks<=7 && hit.m.damage==2 && hit.parts()==0);
  Setup shortened=new Setup();s=shortened.fire();Config.normalRange=4;shortened.finish(s);check(shortened.m.attacks==0 && shortened.parts()==0);Config.normalRange=16;
  Setup blocked=new Setup();s=blocked.fire();blocked.w.blocked=true;blocked.finish(s);check(blocked.m.attacks==0 && blocked.parts()==0);
  Setup denied=new Setup();s=denied.fire();Protection.denyDamage=true;denied.finish(s);Protection.denyDamage=false;check(denied.m.attacks==0 && denied.parts()==0);
  Setup miss=new Setup();s=miss.fire();miss.m.posZ=4;miss.finish(s);check(miss.m.attacks==0 && miss.parts()==0);
  Setup immune=new Setup();immune.m.attackResult=false;s=immune.fire();immune.finish(s);check(immune.m.attacks==1 && immune.parts()==0);
  Setup zero=new Setup();Config.damage.put("gun_turret_damage_wolfpack",0d);s=zero.fire();zero.finish(s);check(zero.m.attacks==0 && zero.parts()==0);Config.damage.clear();
  Setup partial=new Setup();partial.w.spawnLimit=4;s=partial.fire();partial.finish(s);check(partial.m.attacks==1 && partial.parts()==3 && partial.w.spawnAttempts==7);
  Setup off=new Setup();s=off.fire();off.finish(s);check(off.parts()==6);check(off.t.toggleEnabled(off.p));off.w.tickShots();check(off.m.attacks==1);
  Setup changed=new Setup();s=changed.fire();changed.m.attackHook=new Runnable(){public void run(){changed.m.posX=9;}};changed.finish(s);check(changed.m.attacks==1 && changed.parts()==0);
  Setup protect=new Setup();s=protect.fire();protect.finish(s);Protection.denyDamage=true;protect.w.tickShots();Protection.denyDamage=false;check(protect.m.attacks==1);
  Setup resisted=new Setup();s=resisted.fire();resisted.finish(s);resisted.m.hurtResistantTime=17;resisted.m.attackResult=false;resisted.w.tickShots();check(resisted.m.attacks>1 && resisted.m.hurtResistantTime==17);
  Setup custom=new Setup();s=custom.fire();custom.finish(s);custom.m.hurtResistantTime=17;custom.m.attackResult=false;custom.m.attackHook=new Runnable(){public void run(){custom.m.hurtResistantTime=9;}};custom.w.tickShots();check(custom.m.attacks>1 && custom.m.hurtResistantTime==9);
  Setup throwing=new Setup();s=throwing.fire();throwing.finish(s);throwing.m.hurtResistantTime=11;throwing.m.attackHook=new Runnable(){public void run(){throw new RuntimeException();}};throwing.w.tickShots();check(throwing.m.attacks>1 && throwing.m.hurtResistantTime==11);
  Setup unload=new Setup();s=unload.fire();unload.finish(s);unload.w.loaded=false;unload.w.tickShots();check(unload.m.attacks==1);
  Setup bystander=new Setup();s=bystander.fire();bystander.finish(s);EntityPlayer player=new EntityPlayer();player.worldObj=bystander.w;player.posX=8;player.posY=10;player.posZ=1;bystander.w.entities.add(player);bystander.w.tickShots();check(player.attacks==0);
 }
}
