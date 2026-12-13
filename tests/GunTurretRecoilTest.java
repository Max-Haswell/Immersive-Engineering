import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public final class GunTurretRecoilTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static TileEntityGunTurretPrototype gun(World w){
  TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();gun.worldObj=w;gun.xCoord=16;gun.yCoord=64;gun.zCoord=16;w.tile=gun;
  EntityPlayer p=new EntityPlayer();p.worldObj=w;gun.setOwner(p);check(gun.toggleEnabled(p));
  check(gun.receiveEnergy(ForgeDirection.UP,256,false)==256);gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,1,2));
  GunTurretPrototypeTest.Monster target=new GunTurretPrototypeTest.Monster();target.worldObj=w;target.posX=20;target.posY=64;target.posZ=16;w.entities.add(target);
  return gun;
 }
 public static void main(String[] args){
  World server=new World();TileEntityGunTurretPrototype turret=gun(server);GunTurretPrototypeTest.cycle(turret);
  check(server.spawnAttempts==1);NBTTagCompound shot=new NBTTagCompound();turret.writeCustomNBT(shot,true);
  check(shot.getInteger("gunShotSequence")!=0 && shot.getInteger("gunShotTicks")==5);
  World client=new World();client.isRemote=true;TileEntityGunTurretPrototype view=new TileEntityGunTurretPrototype();view.worldObj=client;
  view.readCustomNBT(shot,true);check(view.getClientRecoilTicks()==5);view.updateEntity();check(view.getClientRecoilTicks()==4);
  view.readCustomNBT(shot,true);check(view.getClientRecoilTicks()==4); // same event must not restart
  NBTTagCompound bad=new NBTTagCompound();bad.setInteger("gunShotSequence",100);bad.setInteger("gunShotTicks",6);view.readCustomNBT(bad,true);check(view.getClientRecoilTicks()==4);
  bad.setInteger("gunShotTicks",0);view.readCustomNBT(bad,true);check(view.getClientRecoilTicks()==4);
  bad.setInteger("gunShotTicks",2);view.readCustomNBT(bad,true);check(view.getClientRecoilTicks()==2); // late packet preserves remaining ticks
  bad.setInteger("gunShotSequence",99);bad.setInteger("gunShotTicks",5);view.readCustomNBT(bad,true);check(view.getClientRecoilTicks()==2); // older events ignored
  view.updateEntity();view.updateEntity();check(view.getClientRecoilTicks()==0);
  TileEntityGunTurretPrototype wrap=new TileEntityGunTurretPrototype();wrap.worldObj=client;NBTTagCompound sequence=new NBTTagCompound();
  sequence.setInteger("gunShotSequence",Integer.MAX_VALUE);sequence.setInteger("gunShotTicks",3);wrap.readCustomNBT(sequence,true);check(wrap.getClientRecoilTicks()==3);
  sequence.setInteger("gunShotSequence",Integer.MIN_VALUE);sequence.setInteger("gunShotTicks",5);wrap.readCustomNBT(sequence,true);check(wrap.getClientRecoilTicks()==5);
  view.readCustomNBT(new NBTTagCompound(),false);check(view.getClientRecoilTicks()==0);
  World blocked=new World();blocked.rejectSpawn=true;TileEntityGunTurretPrototype never=gun(blocked);GunTurretPrototypeTest.cycle(never);
  NBTTagCompound noShot=new NBTTagCompound();never.writeCustomNBT(noShot,true);check(blocked.spawnAttempts==1 && !noShot.hasKey("gunShotSequence"));
 }
}
