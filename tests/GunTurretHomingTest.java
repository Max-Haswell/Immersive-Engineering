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
public class GunTurretHomingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Setup {
  World w=new World();TileEntityGunTurretPrototype t=new TileEntityGunTurretPrototype();EntityPlayer p=new EntityPlayer();Monster m=new Monster();
  Setup(int meta){t.worldObj=w;t.yCoord=10;w.tile=t;p.worldObj=w;t.setOwner(p);m.worldObj=w;m.posX=12;m.posY=10;w.entities.add(m);t.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,meta));t.receiveEnergy(ForgeDirection.UP,256,false);check(t.toggleEnabled(p));}
  EntityTurretShot fire(){for(int n=0;n<5;n++){t.updateEntity();w.time++;}check(t.getGuiEnergy()==176 && t.getStackInSlot(0).stackSize==1 && t.getStackInSlot(1).getItemDamage()==0);for(Entity e:w.entities)if(e instanceof EntityTurretShot)return (EntityTurretShot)e;throw new AssertionError("No shot");}
  void finish(EntityTurretShot s){for(int i=0;i<30&&!s.isDead;i++)s.onUpdate();check(s.isDead);}
 }
 public static void main(String[] args){
  Setup guided=new Setup(7);EntityTurretShot s=guided.fire();for(int i=0;i<4;i++)s.onUpdate();guided.m.posZ=2;guided.finish(s);check(guided.m.attacks==1 && guided.m.damage==4 && !guided.m.bypass);
  Setup straight=new Setup(2);s=straight.fire();for(int i=0;i<4;i++)s.onUpdate();straight.m.posZ=2;straight.finish(s);check(straight.m.attacks==0);
  Setup early=new Setup(7);s=early.fire();early.m.posZ=2;for(int i=0;i<5;i++)s.onUpdate();double z=s.motionZ;check(z<0);s.onUpdate();check(s.motionZ>z);early.finish(s);
  Setup revoked=new Setup(7);s=revoked.fire();for(int i=0;i<5;i++)s.onUpdate();Protection.denyDamage=true;s.onUpdate();Protection.denyDamage=false;check(s.isDead && revoked.m.attacks==0);
  Setup blocked=new Setup(7);s=blocked.fire();for(int i=0;i<5;i++)s.onUpdate();blocked.w.blocked=true;blocked.finish(s);check(blocked.m.attacks==0);
  Setup range=new Setup(7);s=range.fire();for(int i=0;i<5;i++)s.onUpdate();range.m.posX=40;range.finish(s);check(range.m.attacks==0);
  Setup invalid=new Setup(7);s=invalid.fire();for(int i=0;i<5;i++)s.onUpdate();invalid.m.posX=Double.NaN;invalid.finish(s);check(invalid.m.attacks==0);
  Setup collateral=new Setup(7);s=collateral.fire();for(int i=0;i<5;i++)s.onUpdate();EntityPlayer p=new EntityPlayer();p.worldObj=collateral.w;p.posX=8;p.posY=10;p.posZ=.2;collateral.w.entities.add(p);collateral.finish(s);check(collateral.m.attacks==0 && p.attacks==0);
  Setup removed=new Setup(7);s=removed.fire();for(int i=0;i<5;i++)s.onUpdate();removed.w.entities.remove(removed.m);Monster replacement=new Monster();replacement.worldObj=removed.w;replacement.posX=removed.m.posX;replacement.posY=removed.m.posY;removed.w.entities.add(replacement);removed.finish(s);check(replacement.attacks==0 && removed.m.attacks==0);
  Setup unload=new Setup(7);s=unload.fire();for(int i=0;i<5;i++)s.onUpdate();unload.w.loaded=false;unload.finish(s);check(unload.m.attacks==0);
 }
}
