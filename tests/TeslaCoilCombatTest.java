import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TeslaCoilCombatTest {
 static class Mob extends EntityLivingBase implements IMob {
  TileEntityTeslaCoil coil; EntityPlayer actor;
  @Override public boolean attackEntityFrom(DamageSource s,float n) {
   check(!coil.toggleHostileMode(actor)); coil.updateEntity(); return super.attackEntityFrom(s,n);
  }
 }
 static class HostilePlayer extends EntityPlayer implements IMob {}
 static class Pet extends net.minecraft.entity.passive.EntityTameable implements IMob {}
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void addEnergy(TileEntityTeslaCoil c,int n){while(n>0){int got=c.receiveEnergy(ForgeDirection.UP,n,false);check(got>0);n-=got;}}
 public static void main(String[] args){
  final World w=new World(); TileEntityTeslaCoil c=new TileEntityTeslaCoil(); c.worldObj=w;c.xCoord=16;c.yCoord=64;c.zCoord=16;w.tile=c;
  EntityPlayer actor=new EntityPlayer();actor.worldObj=w;c.setOwner(actor);
  HostilePlayer player=new HostilePlayer();player.worldObj=w;player.posX=17;player.posY=64;player.posZ=16;w.entities.add(player);
  EntityLivingBase peaceful=new EntityLivingBase();peaceful.worldObj=w;peaceful.posX=17;peaceful.posY=64;peaceful.posZ=16;w.entities.add(peaceful);
  final Mob mob=new Mob();mob.worldObj=w;mob.posX=17;mob.posY=64;mob.posZ=16;mob.coil=c;mob.actor=actor;w.entities.add(mob);
  addEnergy(c,512);c.updateEntity();check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);
  Protection.deny=true;check(!c.toggleHostileMode(actor));Protection.deny=false;
  check(c.toggleHostileMode(actor) && c.isHostileMode());
  Protection.denyDamage=true;c.updateEntity();check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);Protection.denyDamage=false;
  Protection.deny=true;c.updateEntity();check(mob.attacks==0);Protection.deny=false;
  w.powered=false;c.updateEntity();check(mob.attacks==0);w.powered=true;
  w.loaded=false;c.updateEntity();check(mob.attacks==0);w.loaded=true;
  mob.posX=26;c.updateEntity();check(mob.attacks==0);mob.posX=22.6;c.updateEntity();check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);mob.posX=17;
  Protection.hook=new Runnable(){public void run(){mob.posX=30;}};c.updateEntity();Protection.hook=null;check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);mob.posX=17;
  final int[] checks={0};Protection.interactHook=new Runnable(){public void run(){if(++checks[0]==2)w.loaded=false;}};
  c.updateEntity();check(checks[0]==2 && mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);
  Protection.interactHook=null;w.loaded=true;
  // A protection callback can remove an entity without marking it dead or changing its world.
  Protection.hook=new Runnable(){public void run(){w.entities.remove(mob);}};
  c.updateEntity();Protection.hook=null;check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);w.entities.add(mob);
  Protection.hook=new Runnable(){public void run(){mob.health=0;}};
  c.updateEntity();Protection.hook=null;check(mob.attacks==0 && c.getEnergyStored(ForgeDirection.UP)==512);mob.health=20;
  c.updateEntity();check(mob.attacks==1 && mob.damage==6f && "flux".equals(mob.type) && c.getEnergyStored(ForgeDirection.UP)==0);
  check(w.sounds==1 && "immersiveengineering:tesla".equals(w.lastSound));
  check(player.attacks==0 && peaceful.attacks==0);
  NBTTagCompound packet=new NBTTagCompound();c.writeCustomNBT(packet,true);
  check(packet.hasKey("teslaArcSequence") && packet.getInteger("teslaArcX")==128);
  World client=new World();client.isRemote=true;TileEntityTeslaCoil clientCoil=new TileEntityTeslaCoil();clientCoil.worldObj=client;
  clientCoil.readCustomNBT(packet,true);check(clientCoil.getClientArcTicks()==6 && clientCoil.getClientArcX()==.5);
  clientCoil.updateEntity();check(clientCoil.getClientArcTicks()==5);
  clientCoil.readCustomNBT(packet,true);check(clientCoil.getClientArcTicks()==5); // Unrelated sync does not restart the arc.
  NBTTagCompound invalid=new NBTTagCompound();invalid.setInteger("teslaArcSequence",99);invalid.setInteger("teslaArcX",3000);
  clientCoil.readCustomNBT(invalid,true);check(clientCoil.getClientArcSequence()!=99 && clientCoil.getClientArcTicks()==5);
  for(int i=0;i<5;i++)clientCoil.updateEntity();check(clientCoil.getClientArcTicks()==0);
  addEnergy(c,256);check(c.toggleLowPower(actor));
  mob.posX=20;c.updateEntity();check(mob.attacks==1 && c.getEnergyStored(ForgeDirection.UP)==256);
  mob.posX=23;c.updateEntity();check(mob.attacks==1 && c.getEnergyStored(ForgeDirection.UP)==256);
  mob.posX=17;w.soundFails=true;c.updateEntity();check(mob.attacks==2 && c.getEnergyStored(ForgeDirection.UP)==0 && w.sounds==1);w.soundFails=false;
  NBTTagCompound saved=new NBTTagCompound();c.writeCustomNBT(saved,false);
  TileEntityTeslaCoil restored=new TileEntityTeslaCoil();restored.worldObj=w;restored.xCoord=16;restored.yCoord=64;restored.zCoord=16;restored.readCustomNBT(saved,false);w.tile=restored;
  check(!restored.isHostileMode() && restored.isLowPower());
  addEnergy(restored,256);restored.updateEntity();check(mob.attacks==2);
  restored.xCoord=Integer.MAX_VALUE;w.tile=restored;check(restored.toggleHostileMode(actor));restored.updateEntity();check(mob.attacks==2);
  // A target that rejects damage produces no hit sound.
  World rejectWorld=new World();TileEntityTeslaCoil rejectCoil=new TileEntityTeslaCoil();rejectCoil.worldObj=rejectWorld;rejectCoil.xCoord=16;rejectCoil.yCoord=64;rejectCoil.zCoord=16;rejectWorld.tile=rejectCoil;
  EntityPlayer rejectOwner=new EntityPlayer();rejectOwner.worldObj=rejectWorld;rejectCoil.setOwner(rejectOwner);check(rejectCoil.toggleHostileMode(rejectOwner));
  Mob reject=new Mob(){@Override public boolean attackEntityFrom(DamageSource source,float damage){attacks++;return false;}};
  reject.worldObj=rejectWorld;reject.posX=17;reject.posY=64;reject.posZ=16;rejectWorld.entities.add(reject);addEnergy(rejectCoil,512);rejectCoil.updateEntity();
  check(reject.attacks==1 && rejectWorld.sounds==0);
  // Sync callbacks can revoke protection after RF was spent, but before damage.
  final World syncWorld=new World();final TileEntityTeslaCoil syncCoil=new TileEntityTeslaCoil();syncCoil.worldObj=syncWorld;syncCoil.xCoord=16;syncCoil.yCoord=64;syncCoil.zCoord=16;syncWorld.tile=syncCoil;
  EntityPlayer syncOwner=new EntityPlayer();syncOwner.worldObj=syncWorld;syncCoil.setOwner(syncOwner);check(syncCoil.toggleHostileMode(syncOwner));
  final Mob syncMob=new Mob();syncMob.worldObj=syncWorld;syncMob.posX=17;syncMob.posY=64;syncMob.posZ=16;syncMob.coil=syncCoil;syncMob.actor=syncOwner;syncWorld.entities.add(syncMob);
  addEnergy(syncCoil,512);final int[] updates={0};syncWorld.updateHook=new Runnable(){public void run(){if(++updates[0]==2)Protection.denyDamage=true;}};
  syncCoil.updateEntity();syncWorld.updateHook=null;check(updates[0]==2 && syncMob.attacks==0 && syncWorld.sounds==0 && syncCoil.getEnergyStored(ForgeDirection.UP)==0);Protection.denyDamage=false;
  // A tamed creature must never be attacked, including if a protection callback tames it.
  final World petWorld=new World();final TileEntityTeslaCoil petCoil=new TileEntityTeslaCoil();petCoil.worldObj=petWorld;petCoil.xCoord=16;petCoil.yCoord=64;petCoil.zCoord=16;petWorld.tile=petCoil;
  EntityPlayer petOwner=new EntityPlayer();petOwner.worldObj=petWorld;petCoil.setOwner(petOwner);check(petCoil.toggleHostileMode(petOwner));
  final Pet pet=new Pet();pet.worldObj=petWorld;pet.posX=17;pet.posY=64;pet.posZ=16;pet.tamed=true;petWorld.entities.add(pet);
  addEnergy(petCoil,512);petCoil.updateEntity();check(pet.attacks==0 && petCoil.getEnergyStored(ForgeDirection.UP)==512);
  pet.tamed=false;Protection.hook=new Runnable(){public void run(){pet.tamed=true;}};petCoil.updateEntity();Protection.hook=null;
  check(pet.attacks==0 && petCoil.getEnergyStored(ForgeDirection.UP)==512);
  // After an initial window of non-hostile entities, the next scan reaches later mobs.
  World crowded=new World();TileEntityTeslaCoil fair=new TileEntityTeslaCoil();fair.worldObj=crowded;fair.xCoord=16;fair.yCoord=64;fair.zCoord=16;crowded.tile=fair;
  EntityPlayer fairOwner=new EntityPlayer();fairOwner.worldObj=crowded;fair.setOwner(fairOwner);check(fair.toggleHostileMode(fairOwner));
  for(int i=0;i<64;i++){EntityLivingBase neutral=new EntityLivingBase();neutral.worldObj=crowded;neutral.posX=17;neutral.posY=64;neutral.posZ=16;crowded.entities.add(neutral);}
  Mob late=new Mob();late.coil=fair;late.actor=fairOwner;late.worldObj=crowded;late.posX=17;late.posY=64;late.posZ=16;crowded.entities.add(late);
  addEnergy(fair,512);fair.updateEntity();check(late.attacks==0);fair.updateEntity();check(late.attacks==1);
  // The damaging inner field is smaller than the tube field, including its boundary.
  World bounded=new World();TileEntityTeslaCoil other=new TileEntityTeslaCoil();other.worldObj=bounded;other.xCoord=16;other.yCoord=64;other.zCoord=16;bounded.tile=other;
  EntityPlayer user=new EntityPlayer();user.worldObj=bounded;other.setOwner(user);check(other.toggleHostileMode(user));
  Mob edge=new Mob();edge.coil=other;edge.actor=user;edge.worldObj=bounded;edge.posX=22.5;edge.posY=64.5;edge.posZ=16.5;bounded.entities.add(edge);
  addEnergy(other,512);other.updateEntity();check(edge.attacks==1 && other.getEnergyStored(ForgeDirection.UP)==0);
  check(other.toggleLowPower(user));edge.posX=19.5;addEnergy(other,256);other.updateEntity();check(edge.attacks==2 && other.getEnergyStored(ForgeDirection.UP)==0);
 }
}
