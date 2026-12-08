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
 static class Case {
  final World world=new World();final TileEntityGunTurretPrototype turret=new TileEntityGunTurretPrototype();final EntityPlayer owner=new EntityPlayer();final Monster target=new Monster();
  Case(int ammo){turret.worldObj=world;turret.yCoord=10;world.tile=turret;owner.worldObj=world;turret.setOwner(owner);target.worldObj=world;target.posX=8;target.posY=10;world.entities.add(target);turret.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,ammo));turret.receiveEnergy(ForgeDirection.UP,256,false);check(turret.toggleEnabled(owner));}
  EntityTurretShot fire(){for(int i=0;i<5;i++){turret.updateEntity();world.time++;}check(target.attacks==0 && turret.getGuiEnergy()==176 && turret.getStackInSlot(0).stackSize==1 && turret.getStackInSlot(1).stackSize==1);for(Entity e:world.entities)if(e instanceof EntityTurretShot)return (EntityTurretShot)e;throw new AssertionError("No shot");}
  void finish(EntityTurretShot shot){for(int i=0;i<30 && !shot.isDead;i++)shot.onUpdate();check(shot.isDead);}
 }
 public static void main(String[] args)throws Exception {
  Case normal=new Case(2);EntityTurretShot s=normal.fire();double x=s.posX;s.onUpdate();check(!s.isDead && s.posX>x && normal.target.attacks==0);normal.finish(s);check(normal.target.attacks==1 && !normal.target.bypass && normal.target.damage==4);
  final Case nested=new Case(2);final EntityTurretShot nestedShot=nested.fire();nested.target.attackHook=new Runnable(){public void run(){nestedShot.onUpdate();check(!nested.turret.toggleEnabled(nested.owner));}};nested.finish(nestedShot);check(nested.target.attacks==1);
  Case piercing=new Case(3);s=piercing.fire();piercing.finish(s);check(piercing.target.attacks==1 && piercing.target.bypass);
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
  Case missing=new Case(2);s=missing.fire();missing.world.entities.remove(missing.target);missing.finish(s);check(missing.target.attacks==0);
  Case changed=new Case(2);s=changed.fire();changed.target.posZ=4;changed.finish(s);check(changed.target.attacks==0);
  Case noChunk=new Case(2);s=noChunk.fire();noChunk.world.loaded=false;noChunk.finish(s);check(noChunk.target.attacks==0);
  Case removed=new Case(2);s=removed.fire();removed.world.tile=null;removed.finish(s);check(removed.target.attacks==0);
  Case disabled=new Case(2);s=disabled.fire();check(disabled.turret.toggleEnabled(disabled.owner));disabled.finish(s);check(disabled.target.attacks==0);
  Case signal=new Case(2);s=signal.fire();signal.world.powered=false;signal.finish(s);check(signal.target.attacks==0);
  Case tampered=new Case(2);s=tampered.fire();s.motionX=100;tampered.finish(s);check(tampered.target.attacks==0);
  Case reload=new Case(2);s=reload.fire();java.lang.reflect.Method read=EntityTurretShot.class.getDeclaredMethod("readEntityFromNBT",NBTTagCompound.class);read.setAccessible(true);read.invoke(s,new NBTTagCompound());reload.finish(s);check(reload.target.attacks==0);
  World client=new World();client.isRemote=true;EntityTurretShot cosmetic=new EntityTurretShot(client);cosmetic.motionX=1;cosmetic.onUpdate();check(cosmetic.posX==1 && !cosmetic.isDead);
 }
}
