import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import blusunrize.immersiveengineering.common.entities.EntityTurretShot;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Real tile and projectile logic in a fake paired world; not a Forge gameplay test. */
public class GunTurretPairedCombatTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static NBTTagCompound data(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 static class Setup {
  final World w=new World();final TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();
  final TileEntityTwoBlockMachineDummy head=new TileEntityTwoBlockMachineDummy();
  final EntityPlayer owner=new EntityPlayer();final GunTurretPrototypeTest.Monster target=new GunTurretPrototypeTest.Monster();
  Setup(int ammo,int facing){
   Protection.denyX=Integer.MAX_VALUE;Protection.interactHook=null;
   owner.worldObj=w;gun.worldObj=w;gun.yCoord=10;w.tile=gun;head.worldObj=w;head.yCoord=11;w.below=head;
   IEContent.blockGunTurretPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   UUID id=new UUID(100,200);gun.readCustomNBT(data(TwoBlockMachineLink.create(id,true,false,facing,0,10,0,256)),false);
   head.readCustomNBT(data(TwoBlockMachineLink.create(id,true,true,facing,0,10,0,256)),false);
   gun.setOwner(owner);gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,ammo));
   gun.receiveEnergy(ForgeDirection.UP,256,false);check(gun.toggleEnabled(owner));
   target.worldObj=w;target.posX=.5;target.posY=14;target.posZ=.5;w.entities.add(target);w.dummyRay=true;
  }
  void fire(){for(int i=0;i<5;i++){gun.updateEntity();w.time++;}}
  EntityTurretShot shot(){for(Entity e:w.entities)if(e instanceof EntityTurretShot)return (EntityTurretShot)e;return null;}
 }
 public static void main(String[] args){
  for(int direction=2;direction<=5;direction++){
   Setup a=new Setup(2,direction);a.fire();check(a.w.spawnAttempts==1 && a.shot()!=null && a.shot().posY>12);
   a.w.tickShots();check(a.target.attacks==1 && a.gun.getStackInSlot(0).stackSize==1 && a.gun.getStackInSlot(1).stackSize==1);
  }
  for(int ammo:new int[]{2,3,4,6,7,8,9}){
   Setup a=new Setup(ammo,2);a.fire();check(a.w.spawnAttempts==(ammo==4?10:ammo==6?30:1) && a.shot()!=null);
  }
  Setup blocked=new Setup(2,2);Entity visitor=new Entity();visitor.worldObj=blocked.w;visitor.posX=.5;visitor.posY=11;visitor.posZ=.5;blocked.w.entities.add(visitor);
  blocked.fire();check(blocked.w.spawnAttempts==0 && blocked.gun.getGuiEnergy()==256 && blocked.gun.getStackInSlot(0).stackSize==2);
  Setup revoked=new Setup(2,2);revoked.fire();Protection.denyX=0;Protection.denyY=11;Protection.denyZ=0;revoked.w.tickShots();check(revoked.target.attacks==0);Protection.denyX=Integer.MAX_VALUE;
  Setup broken=new Setup(2,2);broken.fire();broken.w.below=null;broken.w.tickShots();check(broken.target.attacks==0);
 }
}
