import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.entities.EntityTurretShot;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class GunTurretProjectileTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Pet extends net.minecraft.entity.passive.EntityTameable implements IMob {}
 static class Case {
  final World world=new World();final TileEntityGunTurretPrototype turret=new TileEntityGunTurretPrototype();final EntityPlayer owner=new EntityPlayer();final Monster target=new Monster();
  Case(int ammo){turret.worldObj=world;turret.yCoord=10;world.tile=turret;owner.worldObj=world;turret.setOwner(owner);target.worldObj=world;target.posX=8;target.posY=10;world.entities.add(target);turret.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,ammo));turret.receiveEnergy(ForgeDirection.UP,256,false);check(turret.toggleEnabled(owner));}
  EntityTurretShot fire(){for(int i=0;i<5;i++){turret.updateEntity();world.time++;}check(target.attacks==0 && turret.getGuiEnergy()==176 && turret.getStackInSlot(0).stackSize==1 && turret.getStackInSlot(1).stackSize==1);for(Entity e:world.entities)if(e instanceof EntityTurretShot)return (EntityTurretShot)e;throw new AssertionError("No shot");}
  void finish(EntityTurretShot shot){for(int i=0;i<30 && !shot.isDead;i++)shot.onUpdate();check(shot.isDead);}
 }
 public static void main(String[] args)throws Exception {
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_casull",7.5);Case custom=new Case(2);EntityTurretShot configShot=custom.fire();custom.finish(configShot);check(custom.target.damage==7.5f);blusunrize.immersiveengineering.common.Config.damage.clear();
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_silver",Double.NaN);Case invalidDamage=new Case(9);configShot=invalidDamage.fire();invalidDamage.finish(configShot);check(invalidDamage.target.damage==4);blusunrize.immersiveengineering.common.Config.damage.clear();
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_armor_piercing",9000d);Case maxDamage=new Case(3);configShot=maxDamage.fire();maxDamage.finish(configShot);check(maxDamage.target.damage==2048);blusunrize.immersiveengineering.common.Config.damage.clear();
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_homing",-1d);Case zeroDamage=new Case(7);configShot=zeroDamage.fire();zeroDamage.finish(configShot);check(zeroDamage.target.attacks==0);blusunrize.immersiveengineering.common.Config.damage.clear();
  Case liveConfig=new Case(2);configShot=liveConfig.fire();blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_casull",0d);liveConfig.finish(configShot);check(liveConfig.target.attacks==0);blusunrize.immersiveengineering.common.Config.damage.clear();
  Case normal=new Case(2);EntityTurretShot s=normal.fire();double x=s.posX;s.onUpdate();check(!s.isDead && s.posX>x && normal.target.attacks==0);normal.finish(s);check(normal.target.attacks==1 && !normal.target.bypass && normal.target.damage==4);
  Case high=new Case(2);high.target.posX=4;high.target.posY=14;high.target.posZ=3;s=high.fire();high.finish(s);check(high.target.attacks==1);
  Case low=new Case(2);low.target.posX=4;low.target.posY=6;low.target.posZ=-2;s=low.fire();low.finish(s);check(low.target.attacks==1);
  final Case nested=new Case(2);final EntityTurretShot nestedShot=nested.fire();nested.target.attackHook=new Runnable(){public void run(){nestedShot.onUpdate();check(!nested.turret.toggleEnabled(nested.owner));}};nested.finish(nestedShot);check(nested.target.attacks==1);
  Case dragon=new Case(6);s=dragon.fire();dragon.finish(s);check(dragon.target.attacks==1 && dragon.target.fireSeconds==3 && dragon.turret.getStackInSlot(1).getItemDamage()==1);
  Case dragonBlocked=new Case(6);dragonBlocked.turret.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,1,0));
  for(int i=0;i<25;i++){dragonBlocked.turret.updateEntity();dragonBlocked.world.time++;}
  check(dragonBlocked.target.attacks==0 && dragonBlocked.turret.getGuiEnergy()==256 && dragonBlocked.turret.getStackInSlot(0).stackSize==2);
  Case dragonTagged=new Case(6);ItemStack tagged=new ItemStack(IEContent.itemBullet,1,6);tagged.energy=1;check(!dragonTagged.turret.isItemValidForSlot(0,tagged));
  Case dragonDenied=new Case(6);s=dragonDenied.fire();Protection.denyDamage=true;dragonDenied.finish(s);Protection.denyDamage=false;check(dragonDenied.target.attacks==0 && dragonDenied.target.fireSeconds==0);
  final Case dragonRevoked=new Case(6);s=dragonRevoked.fire();dragonRevoked.target.attackHook=new Runnable(){public void run(){Protection.denyDamage=true;}};dragonRevoked.finish(s);Protection.denyDamage=false;check(dragonRevoked.target.attacks==1 && dragonRevoked.target.fireSeconds==0);
  final Case dragonMoved=new Case(6);s=dragonMoved.fire();dragonMoved.target.attackHook=new Runnable(){public void run(){dragonMoved.target.posX=9;}};dragonMoved.finish(s);check(dragonMoved.target.attacks==1 && dragonMoved.target.fireSeconds==0);
  final Case dragonRemoved=new Case(6);s=dragonRemoved.fire();dragonRemoved.target.attackHook=new Runnable(){public void run(){dragonRemoved.world.tile=null;}};dragonRemoved.finish(s);check(dragonRemoved.target.attacks==1 && dragonRemoved.target.fireSeconds==0);
  Case dragonNoHit=new Case(6);dragonNoHit.target.attackResult=false;s=dragonNoHit.fire();dragonNoHit.finish(s);check(dragonNoHit.target.attacks==1 && dragonNoHit.target.fireSeconds==0);
  blusunrize.immersiveengineering.common.Config.damage.put("gun_turret_damage_dragon",0d);Case dragonZero=new Case(6);s=dragonZero.fire();dragonZero.finish(s);check(dragonZero.target.attacks==0 && dragonZero.target.fireSeconds==0);blusunrize.immersiveengineering.common.Config.damage.clear();
  Case piercing=new Case(3);s=piercing.fire();piercing.finish(s);check(piercing.target.attacks==1 && piercing.target.bypass);
  Case silver=new Case(9);s=silver.fire();silver.finish(s);check(silver.target.attacks==1 && silver.target.damage==4 && !silver.target.bypass && silver.target.source instanceof com.emoniph.witchery.util.EntityDamageSourceIndirectSilver && silver.target.source.projectile && silver.target.type.equals("ieRevolver_silver"));check(((net.minecraft.util.EntityDamageSourceIndirect)silver.target.source).direct==s && ((net.minecraft.util.EntityDamageSourceIndirect)silver.target.source).indirect==null && silver.turret.getStackInSlot(1).getItemDamage()==0);
  Case silverDenied=new Case(9);s=silverDenied.fire();Protection.denyDamage=true;silverDenied.finish(s);Protection.denyDamage=false;check(silverDenied.target.attacks==0);
  Case forged=new Case(2);s=forged.fire();check(!forged.turret.impactProjectile(s,forged.target,3,forged.target.posX,forged.target.posY,forged.target.posZ));check(forged.target.attacks==0);forged.finish(s);check(forged.target.attacks==1 && !forged.target.bypass);
  Case shifted=new Case(2);s=shifted.fire();shifted.turret.yCoord=11;shifted.finish(s);check(shifted.target.attacks==0);
  Case wall=new Case(2);s=wall.fire();wall.world.blocked=true;wall.finish(s);check(wall.target.attacks==0);
  Case revoked=new Case(2);s=revoked.fire();Protection.denyDamage=true;revoked.finish(s);Protection.denyDamage=false;check(revoked.target.attacks==0);
  Case region=new Case(2);s=region.fire();Protection.deny=true;region.finish(s);Protection.deny=false;check(region.target.attacks==0);
  Case player=new Case(2);s=player.fire();EntityPlayer bystander=new EntityPlayer();bystander.worldObj=player.world;bystander.posX=3;bystander.posY=10;bystander.posZ=.33;player.world.entities.add(bystander);player.finish(s);check(player.target.attacks==0 && bystander.attacks==0);
  Case other=new Case(2);s=other.fire();Monster collateral=new Monster();collateral.worldObj=other.world;collateral.posX=3;collateral.posY=10;collateral.posZ=.33;other.world.entities.add(collateral);other.finish(s);check(other.target.attacks==0 && collateral.attacks==0);
  final Case shiftedDuringScan=new Case(2);s=shiftedDuringScan.fire();
  Entity shifting=new Entity(){@Override public boolean canBeCollidedWith(){shiftedDuringScan.target.posX=9;return false;}};
  shifting.worldObj=shiftedDuringScan.world;shifting.posX=8;shifting.posY=10;shifting.posZ=0;shiftedDuringScan.world.entities.add(shifting);
  shiftedDuringScan.finish(s);check(shiftedDuringScan.target.attacks==0);
  Case tie=new Case(2);s=tie.fire();Monster overlap=new Monster();overlap.worldObj=tie.world;overlap.posX=tie.target.posX;overlap.posY=tie.target.posY;overlap.posZ=tie.target.posZ;tie.world.entities.add(overlap);tie.finish(s);check(tie.target.attacks==0 && overlap.attacks==0);
  Case crowd=new Case(2);s=crowd.fire();for(int i=0;i<257;i++){Entity e=new Entity();e.worldObj=crowd.world;e.posX=2;e.posY=10;e.posZ=.4;crowd.world.entities.add(e);}crowd.finish(s);check(crowd.target.attacks==0);
  Case boundary=new Case(2);s=boundary.fire();boundary.world.unloadedFromX=4;boundary.finish(s);check(boundary.target.attacks==0 && s.posX<4);
  Case expired=new Case(2);s=expired.fire();s.motionX=0;s.motionY=0;s.motionZ=-1;expired.finish(s);check(expired.target.attacks==0);
  Case invalidVelocity=new Case(2);s=invalidVelocity.fire();s.motionX=Double.NaN;invalidVelocity.finish(s);check(invalidVelocity.target.attacks==0);
  Case spawnFailure=new Case(2);spawnFailure.world.rejectSpawn=true;for(int i=0;i<5;i++){spawnFailure.turret.updateEntity();spawnFailure.world.time++;}check(spawnFailure.target.attacks==0 && spawnFailure.turret.getGuiEnergy()==176 && spawnFailure.turret.getStackInSlot(1).stackSize==1);
  Case friend=new Case(2);friend.world.entities.remove(friend.target);Pet pet=new Pet();pet.worldObj=friend.world;pet.posX=8;pet.posY=10;pet.tamed=true;friend.world.entities.add(pet);for(int i=0;i<5;i++){friend.turret.updateEntity();friend.world.time++;}check(pet.attacks==0 && friend.turret.getGuiEnergy()==256);
  pet.tamed=false;while(friend.world.time%20!=0){friend.turret.updateEntity();friend.world.time++;}for(int i=0;i<5;i++){friend.turret.updateEntity();friend.world.time++;}EntityTurretShot petShot=null;for(Entity e:friend.world.entities)if(e instanceof EntityTurretShot)petShot=(EntityTurretShot)e;check(petShot==null && pet.attacks==0); // Ownable creatures are excluded even when untamed.

  Case missing=new Case(2);s=missing.fire();missing.world.entities.remove(missing.target);missing.finish(s);check(missing.target.attacks==0);
  Case changed=new Case(2);s=changed.fire();changed.target.posZ=4;changed.finish(s);check(changed.target.attacks==0);
  Case noChunk=new Case(2);s=noChunk.fire();noChunk.world.loaded=false;noChunk.finish(s);check(noChunk.target.attacks==0);
  Case removed=new Case(2);s=removed.fire();removed.world.tile=null;removed.finish(s);check(removed.target.attacks==0);
  Case disabled=new Case(2);s=disabled.fire();check(disabled.turret.toggleEnabled(disabled.owner));disabled.finish(s);check(disabled.target.attacks==0);
  Case toggled=new Case(2);s=toggled.fire();check(toggled.turret.toggleEnabled(toggled.owner));check(toggled.turret.toggleEnabled(toggled.owner));toggled.finish(s);check(toggled.target.attacks==0);
  Case changedOwner=new Case(2);s=changedOwner.fire();EntityPlayer replacement=new EntityPlayer();replacement.worldObj=changedOwner.world;changedOwner.turret.setOwner(replacement);changedOwner.finish(s);check(changedOwner.target.attacks==1); // Existing ownership cannot be replaced.
  Case reloadedOwner=new Case(2);s=reloadedOwner.fire();NBTTagCompound ownershipState=new NBTTagCompound();reloadedOwner.turret.writeCustomNBT(ownershipState,false);
  TileEntityGunTurretPrototype otherOwner=new TileEntityGunTurretPrototype();otherOwner.setOwner(replacement);NBTTagCompound otherState=new NBTTagCompound();otherOwner.writeCustomNBT(otherState,false);
  ownershipState.setTag("gunTurretOwner",otherState.getCompoundTag("gunTurretOwner"));reloadedOwner.turret.readCustomNBT(ownershipState,false);
  check(reloadedOwner.turret.toggleEnabled(reloadedOwner.owner));reloadedOwner.finish(s);check(reloadedOwner.target.attacks==0);
  Case range=new Case(2);s=range.fire();check(range.turret.toggleRange(range.owner));check(range.turret.toggleRange(range.owner));range.finish(s);check(range.target.attacks==0);
  Case tileReload=new Case(2);s=tileReload.fire();NBTTagCompound state=new NBTTagCompound();tileReload.turret.writeCustomNBT(state,false);tileReload.turret.readCustomNBT(state,false);check(tileReload.turret.toggleEnabled(tileReload.owner));tileReload.finish(s);check(tileReload.target.attacks==0);
  Case powerMode=new Case(2);s=powerMode.fire();check(powerMode.turret.toggleExport(powerMode.owner));check(powerMode.turret.toggleExport(powerMode.owner));powerMode.finish(s);check(powerMode.target.attacks==0);
  Case droppedSignal=new Case(2);s=droppedSignal.fire();droppedSignal.world.powered=false;s.onUpdate();droppedSignal.world.powered=true;droppedSignal.finish(s);check(droppedSignal.target.attacks==0);
  Case signal=new Case(2);s=signal.fire();signal.world.powered=false;signal.finish(s);check(signal.target.attacks==0);
  Case tampered=new Case(2);s=tampered.fire();s.motionX=100;tampered.finish(s);check(tampered.target.attacks==0);
  Case reload=new Case(2);s=reload.fire();java.lang.reflect.Method read=EntityTurretShot.class.getDeclaredMethod("readEntityFromNBT",NBTTagCompound.class);read.setAccessible(true);read.invoke(s,new NBTTagCompound());reload.finish(s);check(reload.target.attacks==0);
  World client=new World();client.isRemote=true;EntityTurretShot cosmetic=new EntityTurretShot(client);cosmetic.motionX=1;cosmetic.onUpdate();check(cosmetic.posX==1 && !cosmetic.isDead && Math.abs(cosmetic.rotationYaw-90)<.01);for(int i=0;i<30;i++)cosmetic.onUpdate();check(cosmetic.isDead);
 }
}
