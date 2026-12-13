import java.util.UUID;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class TeslaPairManagementTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static NBTTagCompound tag(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 public static void main(String[] args){
  for(int direction=0;direction<6;direction++){
   final World w=new World();final EntityPlayer player=new EntityPlayer();player.worldObj=w;
   final TileEntityTeslaCoil coil=new TileEntityTeslaCoil();coil.worldObj=w;coil.xCoord=15;coil.yCoord=70;coil.zCoord=0;w.tile=coil;
   final TileEntityTwoBlockMachineDummy aux=new TileEntityTwoBlockMachineDummy();aux.worldObj=w;
   TwoBlockMachineLink master=TwoBlockMachineLink.create(new UUID(1,2),false,false,direction,15,70,0,256);
   TwoBlockMachineLink dummy=TwoBlockMachineLink.create(new UUID(1,2),false,true,direction,15,70,0,256);
   TwoBlockMachineLayout.Position pos=dummy.position();aux.xCoord=pos.x;aux.yCoord=pos.y;aux.zCoord=pos.z;w.below=aux;
   IEContent.blockTeslaCoilPrototype=w.firstBlock=new Block();IEContent.blockTwoBlockMachineDummy=w.secondBlock=new Block();
   coil.readCustomNBT(tag(master),false);aux.readCustomNBT(tag(dummy),false);
   check(coil.toggleLowPower(player));check(coil.toggleRedstoneInverted(player));check(coil.toggleEnergyExport(player));check(coil.toggleHostileMode(player));
   Protection.denyX=pos.x;Protection.denyY=pos.y;Protection.denyZ=pos.z;
   check(!coil.toggleLowPower(player) && !coil.toggleRedstoneInverted(player) && !coil.toggleEnergyExport(player) && !coil.toggleHostileMode(player));
   Protection.denyX=Integer.MAX_VALUE;
   player.denyX=pos.x;player.denyY=pos.y;player.denyZ=pos.z;check(!coil.toggleLowPower(player));player.denyX=Integer.MAX_VALUE;
   player.farX=pos.x;player.farY=pos.y;player.farZ=pos.z;check(!coil.toggleLowPower(player));player.farX=Integer.MAX_VALUE;
   player.isDead=true;check(!coil.toggleLowPower(player));player.isDead=false;
   player.inventory.currentItem=9;check(!coil.toggleLowPower(player));player.inventory.currentItem=0;
   w.loaded=false;check(!coil.toggleLowPower(player));w.loaded=true;
   Protection.interactHook=new Runnable(){public void run(){w.loaded=false;}};
   check(!coil.toggleLowPower(player));Protection.interactHook=null;w.loaded=true;
   Protection.interactHook=new Runnable(){public void run(){w.below=null;}};
   check(!coil.toggleLowPower(player));Protection.interactHook=null;w.below=aux;
   player.editHook=new Runnable(){public void run(){player.capabilities.isCreativeMode=true;}};
   check(!coil.toggleLowPower(player));player.editHook=null;player.capabilities.isCreativeMode=false;
   player.editHook=new Runnable(){public void run(){player.isDead=true;}};
   check(!coil.toggleLowPower(player));player.editHook=null;player.isDead=false;
   // RF recovery cannot bypass the second cell's permission check.
   check(coil.toggleEnergyExport(player));check(coil.receiveEnergy(net.minecraftforge.common.util.ForgeDirection.UP,20,false)==20);check(coil.toggleEnergyExport(player));
   player.inventory.held=new net.minecraft.item.ItemStack(new TeslaCoilPrototypeTest.Battery());
   Protection.denyX=pos.x;Protection.denyY=pos.y;Protection.denyZ=pos.z;
   check(!coil.chargeHeldItem(player) && player.inventory.held.energy==0 && coil.getEnergyStored(net.minecraftforge.common.util.ForgeDirection.UP)==20);
   Protection.denyX=Integer.MAX_VALUE;check(coil.chargeHeldItem(player) && player.inventory.held.energy==20);player.inventory.held=null;
   aux.readCustomNBT(tag(TwoBlockMachineLink.create(new UUID(3,4),false,true,direction,15,70,0,256)),false);
   check(!coil.toggleLowPower(player));aux.readCustomNBT(tag(dummy),false);
   NBTTagCompound corrupt=tag(master);corrupt.getCompoundTag("IETwoBlockLink").setInteger("version",99);
   coil.readCustomNBT(corrupt,false);check(!coil.toggleLowPower(player));
   coil.readCustomNBT(new NBTTagCompound(),false);check(coil.toggleLowPower(player)); // old saves stay usable
  }
 }
}
