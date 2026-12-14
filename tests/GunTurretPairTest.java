import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public final class GunTurretPairTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static NBTTagCompound tag(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 static boolean powered(TileEntityGunTurretPrototype tile)throws Exception{java.lang.reflect.Method m=tile.getClass().getDeclaredMethod("isPowered");m.setAccessible(true);return (Boolean)m.invoke(tile);}
 public static void main(String[] args)throws Exception{
  for(int direction=2;direction<6;direction++){
   final World w=new World();final EntityPlayer player=new EntityPlayer();player.worldObj=w;player.openContainer=new Object();
   final TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();gun.worldObj=w;gun.xCoord=15;gun.yCoord=70;gun.zCoord=0;w.tile=gun;
   final TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();aux.worldObj=w;aux.xCoord=15;aux.yCoord=71;aux.zCoord=0;w.below=aux;
   TwoBlockMachineLink master=TwoBlockMachineLink.create(new UUID(1,2),true,false,direction,15,70,0,256);
   TwoBlockMachineLink dummy=TwoBlockMachineLink.create(new UUID(1,2),true,true,direction,15,70,0,256);
   IEContent.blockGunTurretPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   gun.readCustomNBT(tag(master),false);aux.readCustomNBT(tag(dummy),false);
   check(powered(gun) && gun.canAccessGui(player));
   gun.setOwner(player);check(gun.toggleEnabled(player));
   GunTurretPrototypeTest.Monster target=new GunTurretPrototypeTest.Monster();target.worldObj=w;target.posX=19;target.posY=70;w.entities.add(target);
   java.lang.reflect.Method valid=gun.getClass().getDeclaredMethod("validTarget",net.minecraft.entity.EntityLivingBase.class);valid.setAccessible(true);
   check((Boolean)valid.invoke(gun,target));
   Protection.denyX=15;Protection.denyY=71;Protection.denyZ=0;check(!(Boolean)valid.invoke(gun,target));Protection.denyX=Integer.MAX_VALUE;
   check((Boolean)valid.invoke(gun,target));check(gun.toggleEnabled(player));
   check(gun.toggleRange(player) && gun.toggleExport(player) && gun.toggleAutoOutput(player));
   check(gun.toggleEnabled(player) && gun.toggleEnabled(player));
   check(gun.toggleRedstoneInverted(player) && !powered(gun));check(gun.toggleRedstoneInverted(player) && powered(gun));
   check(gun.toggleWhitelist(player,player.openContainer));check(gun.editTargetName(player,"Zombie",true,player.openContainer));
   Protection.denyX=15;Protection.denyY=71;Protection.denyZ=0;
   check(!gun.canAccessGui(player) && !gun.toggleRange(player) && !gun.toggleExport(player) && !gun.toggleAutoOutput(player));
   check(!gun.toggleEnabled(player) && !gun.toggleRedstoneInverted(player) && !gun.toggleWhitelist(player,player.openContainer));
   check(!gun.editTargetName(player,"Zombie",false,player.openContainer));
   player.inventory.held=new net.minecraft.item.ItemStack(IEContent.itemBullet,2,2);
   check(!gun.exchangeAmmo(player) && player.inventory.held.stackSize==2 && gun.getStackInSlot(0)==null);
   Protection.denyX=Integer.MAX_VALUE;check(gun.exchangeAmmo(player) && player.inventory.held==null && gun.getStackInSlot(0).stackSize==2);
   check(gun.toggleExport(player));check(gun.receiveEnergy(net.minecraftforge.common.util.ForgeDirection.UP,30,false)==30);check(gun.toggleExport(player));
   player.inventory.held=new net.minecraft.item.ItemStack(new GunTurretPrototypeTest.Battery());
   Protection.denyX=15;Protection.denyY=71;Protection.denyZ=0;
   check(!gun.chargeHeldItem(player) && player.inventory.held.energy==0 && gun.getEnergyStored(net.minecraftforge.common.util.ForgeDirection.UP)==30);
   Protection.denyX=Integer.MAX_VALUE;check(gun.chargeHeldItem(player) && player.inventory.held.energy==30);player.inventory.held=null;
   player.denyX=15;player.denyY=71;player.denyZ=0;check(!gun.toggleRange(player));player.denyX=Integer.MAX_VALUE;
   player.isDead=true;check(!gun.canAccessGui(player));player.isDead=false;
   player.inventory.currentItem=9;check(!gun.toggleRange(player));player.inventory.currentItem=0;
   player.editHook=new Runnable(){public void run(){player.capabilities.isCreativeMode=true;}};
   check(!gun.toggleRange(player));player.editHook=null;player.capabilities.isCreativeMode=false;
   Protection.interactHook=new Runnable(){public void run(){w.below=null;}};
   check(!gun.toggleRange(player));Protection.interactHook=null;w.below=aux;
   w.powerHook=new Runnable(){public void run(){w.below=null;}};
   check(!powered(gun));w.powerHook=null;w.below=aux;
   aux.readCustomNBT(tag(TwoBlockMachineLink.create(new UUID(3,4),true,true,direction,15,70,0,256)),false);
   check(!powered(gun) && !gun.toggleRange(player));
   NBTTagCompound corrupt=tag(master);corrupt.getCompoundTag("IETwoBlockLink").setInteger("version",99);
   gun.readCustomNBT(corrupt,false);check(!powered(gun) && !gun.canAccessGui(player));
   gun.readCustomNBT(new NBTTagCompound(),false);check(powered(gun) && gun.canAccessGui(player));
  }
  // An upward shot exits the linked upper cell before tracing, but checks
  // the otherwise skipped region for any collidable bystander.
  World up=new World();EntityPlayer owner=new EntityPlayer();owner.worldObj=up;
  TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();gun.worldObj=up;gun.yCoord=10;up.tile=gun;
  TileEntityTwoBlockMachineDummy head=new TileEntityTwoBlockMachineDummy();head.worldObj=up;head.yCoord=11;up.below=head;
  IEContent.blockGunTurretPrototype=up.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=up.secondBlock=new Block();
  UUID id=new UUID(101,102);gun.readCustomNBT(tag(TwoBlockMachineLink.create(id,true,false,2,0,10,0,256)),false);
  head.readCustomNBT(tag(TwoBlockMachineLink.create(id,true,true,2,0,10,0,256)),false);
  gun.setOwner(owner);gun.setInventorySlotContents(0,new net.minecraft.item.ItemStack(IEContent.itemBullet,2,2));
  gun.receiveEnergy(net.minecraftforge.common.util.ForgeDirection.UP,256,false);check(gun.toggleEnabled(owner));
  GunTurretPrototypeTest.Monster above=new GunTurretPrototypeTest.Monster();above.worldObj=up;above.posX=.5;above.posY=14;above.posZ=.5;up.entities.add(above);up.dummyRay=true;
  java.lang.reflect.Method valid=gun.getClass().getDeclaredMethod("validTarget",net.minecraft.entity.EntityLivingBase.class);valid.setAccessible(true);
  check((Boolean)valid.invoke(gun,above));
  net.minecraft.entity.Entity bystander=new net.minecraft.entity.Entity();bystander.worldObj=up;bystander.posX=.5;bystander.posY=11;bystander.posZ=.5;up.entities.add(bystander);
  check(!(Boolean)valid.invoke(gun,above));up.entities.remove(bystander);
  for(int n=0;n<5;n++){gun.updateEntity();up.time++;}
  check(up.spawnAttempts==1);blusunrize.immersiveengineering.common.entities.EntityTurretShot shot=null;
  for(net.minecraft.entity.Entity e:up.entities)if(e instanceof blusunrize.immersiveengineering.common.entities.EntityTurretShot)shot=(blusunrize.immersiveengineering.common.entities.EntityTurretShot)e;
  check(shot!=null && shot.posY>12);up.tickShots();check(above.attacks==1);
  World client=new World();client.isRemote=true;TileEntityGunTurretPrototype visual=new TileEntityGunTurretPrototype();visual.worldObj=client;visual.xCoord=10;visual.yCoord=64;visual.zCoord=-3;
  AxisAlignedBB normal=visual.getRenderBoundingBox();NBTTagCompound trace=new NBTTagCompound();trace.setInteger("gunTraceSequence",1);trace.setInteger("gunTraceX",4096);trace.setInteger("gunTraceY",-4096);trace.setInteger("gunTraceZ",2048);visual.readCustomNBT(trace,true);
  AxisAlignedBB active=visual.getRenderBoundingBox();check(active.d>=26.75 && active.b<=48.25 && active.f>=5.75);
  for(int i=0;i<5;i++)visual.updateEntity();AxisAlignedBB done=visual.getRenderBoundingBox();check(done.a==normal.a && done.b==normal.b && done.f==normal.f);
  trace.setInteger("gunTraceSequence",2);trace.setInteger("gunTraceX",4097);visual.readCustomNBT(trace,true);check(visual.getClientTraceTicks()==0);
 }
}
