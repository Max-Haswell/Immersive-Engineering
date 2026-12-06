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

public class GunTurretPrototypeTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class HostilePlayer extends EntityPlayer implements IMob {}
 public static void main(String[] args){
  final World world=new World(); final TileEntityGunTurretPrototype tile=new TileEntityGunTurretPrototype();
  tile.worldObj=world;world.tile=tile;
  final EntityPlayer player=new EntityPlayer();player.worldObj=world;
  Monster hostile=new Monster();hostile.worldObj=world;hostile.posX=5;hostile.posY=0;hostile.posZ=0;
  EntityLivingBase passive=new EntityLivingBase();passive.worldObj=world;passive.posX=1;
  HostilePlayer victim=new HostilePlayer();victim.worldObj=world;victim.posX=2;
  world.entities.add(passive);world.entities.add(victim);world.entities.add(hostile);
  ItemStack bullets=new ItemStack(IEContent.itemBullet,3,2);
  check(tile.isItemValidForSlot(0,bullets) && !tile.isItemValidForSlot(1,bullets));
  tile.setInventorySlotContents(0,bullets);check(tile.receiveEnergy(ForgeDirection.UP,256,false)==256);
  check(tile.toggleEnabled(player));tile.updateEntity();check(hostile.attacks==0 && bullets.stackSize==3); // no owner
  tile.setOwner(player);world.blocked=true;tile.updateEntity();check(hostile.attacks==0 && bullets.stackSize==3);
  world.blocked=false;Protection.denyDamage=true;tile.updateEntity();check(hostile.attacks==0 && bullets.stackSize==3);
  Protection.denyDamage=false;world.loaded=false;tile.updateEntity();check(hostile.attacks==0);world.loaded=true;
  world.powered=false;tile.updateEntity();check(hostile.attacks==0);world.powered=true;
  final Monster moving=hostile;
  Protection.hook=new Runnable(){public void run(){moving.posX=6;}};
  tile.updateEntity();Protection.hook=null;check(hostile.attacks==0 && bullets.stackSize==3);hostile.posX=5;
  final boolean[] blocked={false};
  Protection.hook=new Runnable(){public void run(){
   check(!tile.toggleEnabled(player) && !tile.toggleExport(player) && tile.decrStackSize(0,1)==null);
   check(tile.receiveEnergy(ForgeDirection.UP,50,false)==0);tile.updateEntity();blocked[0]=true;
  }};
  tile.updateEntity();Protection.hook=null;
  check(blocked[0] && hostile.attacks==1 && hostile.damage==4 && victim.attacks==0 && passive.attacks==0);
  check(bullets.stackSize==2 && tile.getStackInSlot(1).stackSize==1 && tile.getEnergyStored(ForgeDirection.UP)==176);
  final int[] calls={0};
  Protection.hook=new Runnable(){public void run(){if(++calls[0]==3)Protection.denyDamage=true;}};
  tile.updateEntity();Protection.hook=null;Protection.denyDamage=false;
  check(hostile.attacks==1 && bullets.stackSize==1 && tile.getStackInSlot(1).stackSize==2 && tile.getEnergyStored(ForgeDirection.UP)==96);
  check(!tile.canExtractItem(0,bullets,0) && tile.canExtractItem(1,tile.getStackInSlot(1),0));
  tile.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,64,0));tile.updateEntity();check(hostile.attacks==1 && bullets.stackSize==1);
  tile.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,1,0));
  NBTTagCompound saved=new NBTTagCompound();tile.writeCustomNBT(saved,false);
  TileEntityGunTurretPrototype restored=new TileEntityGunTurretPrototype();restored.worldObj=world;world.tile=restored;restored.readCustomNBT(saved,false);
  check(!restored.isEnabled() && !restored.isExport() && restored.getStackInSlot(0).stackSize==1 && restored.getStackInSlot(1).stackSize==1 && restored.getEnergyStored(ForgeDirection.UP)==96);
  restored.updateEntity();check(hostile.attacks==1);
  check(restored.canExtractItem(0,restored.getStackInSlot(0),0));
  check(restored.toggleExport(player));check(restored.extractEnergy(ForgeDirection.DOWN,500,false)==96 && !restored.isEmptyForRemoval());
  restored.decrStackSize(0,64);restored.decrStackSize(1,64);check(restored.isEmptyForRemoval());
 }
}
