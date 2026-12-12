import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class GunTurretCycleTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class Setup {
  final World w=new World();final TileEntityGunTurretPrototype gun=new TileEntityGunTurretPrototype();final EntityPlayer player=new EntityPlayer();final Monster target=new Monster();
  Setup(){gun.worldObj=w;w.tile=gun;player.worldObj=w;target.worldObj=w;target.posX=5;w.entities.add(target);gun.setOwner(player);gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,3,2));gun.receiveEnergy(ForgeDirection.UP,256,false);check(gun.toggleEnabled(player));}
  void tick(){gun.updateEntity();w.time++;}
  void first(){tick();check(gun.getGuiCharge()==1 && target.attacks==0 && gun.getGuiEnergy()==256);}
  void unchanged(){check(target.attacks==0 && gun.getGuiEnergy()==256 && gun.getStackInSlot(0).stackSize==3 && gun.getGuiCharge()==0);}
 }
 public static void main(String[] args){
  Setup a=new Setup();a.first();NBTTagCompound aim=new NBTTagCompound();a.gun.writeCustomNBT(aim,true);check(aim.getBoolean("gunAimActive") && aim.getInteger("gunAimX")==1152);
  World clientWorld=new World();clientWorld.isRemote=true;TileEntityGunTurretPrototype client=new TileEntityGunTurretPrototype();client.worldObj=clientWorld;client.readCustomNBT(aim,true);
  check(client.isClientTracking() && Math.abs(client.getClientAimX()-4.5)<.001 && client.getClientTraceTicks()==0);
  client.updateEntity();check(client.getVisualYaw(0)==0 && client.getVisualYaw(1)<-30 && client.getVisualYaw(.5f)<0);
  a.target.posX=6;a.tick();NBTTagCompound moved=new NBTTagCompound();a.gun.writeCustomNBT(moved,true);check(moved.getInteger("gunAimX")==1408);client.readCustomNBT(moved,true);check(Math.abs(client.getClientAimX()-5.5)<.001);
  a.tick();a.tick();check(a.target.attacks==0 && a.gun.getGuiCharge()==4);a.tick();check(a.target.attacks==0);a.w.tickShots();check(a.target.attacks==1 && a.gun.getGuiEnergy()==176 && a.gun.getGuiCooldown()==5 && a.gun.getStackInSlot(1).stackSize==1);
  NBTTagCompound after=new NBTTagCompound();a.gun.writeCustomNBT(after,true);check(!after.getBoolean("gunAimActive") && after.getInteger("gunTraceSequence")==0);client.readCustomNBT(after,true);check(!client.isClientTracking() && client.getClientTraceTicks()==0);
  float aimed=Math.abs(client.getVisualYaw(1));client.updateEntity();check(Math.abs(client.getVisualYaw(1))<aimed);
  for(int i=0;i<50;i++)client.updateEntity();check(client.getVisualYaw(1)==0 && client.getVisualPitch(1)==0);
  NBTTagCompound bad=new NBTTagCompound();bad.setBoolean("gunAimActive",true);bad.setInteger("gunAimX",5000);client.readCustomNBT(bad,true);check(!client.isClientTracking());
  a.w.time=20;a.tick();check(a.target.attacks==1 && a.gun.getGuiCooldown()==4 && a.gun.getGuiCharge()==0);
  Setup rearm=new Setup();rearm.first();check(rearm.gun.toggleEnabled(rearm.player) && rearm.gun.toggleEnabled(rearm.player));rearm.tick();rearm.unchanged();
  Setup swap=new Setup();swap.first();swap.gun.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,3,3));swap.tick();check(swap.target.attacks==0 && swap.gun.getGuiEnergy()==256 && swap.gun.getGuiCharge()==0);
  Setup casingChange=new Setup();casingChange.first();casingChange.gun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,1,0));casingChange.tick();casingChange.unchanged();
  Setup power=new Setup();power.first();power.w.powered=false;power.tick();power.unchanged();
  Setup denied=new Setup();denied.first();Protection.denyDamage=true;denied.tick();Protection.denyDamage=false;denied.unchanged();
  Setup wall=new Setup();wall.first();wall.w.blocked=true;wall.tick();wall.unchanged();
  Setup unloaded=new Setup();unloaded.first();unloaded.w.loaded=false;unloaded.tick();unloaded.unchanged();
  Setup missing=new Setup();missing.first();missing.w.entities.remove(missing.target);missing.tick();missing.unchanged();
  Setup dead=new Setup();dead.first();dead.target.health=0;dead.tick();dead.unchanged();
  Setup name=new Setup();name.first();name.target.name="Changed";name.player.openContainer=name;check(name.gun.toggleEnabled(name.player));
  check(name.gun.editTargetName(name.player,"Changed",true,name));check(name.gun.toggleEnabled(name.player));name.tick();name.unchanged();
  Setup lostRf=new Setup();lostRf.first();check(lostRf.gun.toggleExport(lostRf.player));lostRf.gun.extractEnergy(ForgeDirection.UP,256,false);check(lostRf.gun.toggleExport(lostRf.player));lostRf.tick();check(lostRf.target.attacks==0 && lostRf.gun.getGuiCharge()==0 && lostRf.gun.getStackInSlot(0).stackSize==3);
  Setup distant=new Setup();distant.first();distant.target.posX=30;distant.tick();distant.unchanged();
  Setup closed=new Setup();closed.first();check(closed.gun.toggleEnabled(closed.player));closed.tick();closed.unchanged();
  Setup export=new Setup();export.first();check(export.gun.toggleExport(export.player));export.tick();export.unchanged();
  Setup blocked=new Setup();blocked.first();EntityPlayer bystander=new EntityPlayer();bystander.worldObj=blocked.w;bystander.posX=2;bystander.posZ=.33;blocked.w.entities.add(bystander);blocked.tick();blocked.unchanged();
  Setup noAmmo=new Setup();noAmmo.first();noAmmo.gun.setInventorySlotContents(0,null);noAmmo.tick();check(noAmmo.target.attacks==0 && noAmmo.gun.getGuiEnergy()==256 && noAmmo.gun.getGuiCharge()==0);
  Setup full=new Setup();full.first();full.gun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,64,0));full.tick();full.unchanged();
  Setup replacement=new Setup();replacement.first();replacement.w.tile=new TileEntityGunTurretPrototype();replacement.tick();replacement.unchanged();
  // Bounded scan rotates past an initial page of non-hostile entities.
  Setup crowded=new Setup();crowded.w.entities.clear();
  for(int i=0;i<64;i++){EntityLivingBase neutral=new EntityLivingBase();neutral.worldObj=crowded.w;neutral.posX=0;neutral.posZ=10;crowded.w.entities.add(neutral);}
  crowded.w.entities.add(crowded.target);crowded.tick();check(crowded.gun.getGuiCharge()==0);
  crowded.w.time=20;crowded.tick();check(crowded.gun.getGuiCharge()==1);
  for(int i=0;i<4;i++)crowded.tick();crowded.w.tickShots();check(crowded.target.attacks==1);
  Setup saved=new Setup();saved.first();NBTTagCompound save=new NBTTagCompound();saved.gun.writeCustomNBT(save,false);TileEntityGunTurretPrototype restored=new TileEntityGunTurretPrototype();restored.worldObj=saved.w;saved.w.tile=restored;restored.readCustomNBT(save,false);check(!restored.isEnabled() && restored.getGuiCharge()==0 && restored.getGuiCooldown()==0);NBTTagCompound restoredDesc=new NBTTagCompound();restored.writeCustomNBT(restoredDesc,true);check(!restoredDesc.getBoolean("gunAimActive"));
 }
}
