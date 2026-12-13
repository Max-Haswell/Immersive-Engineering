package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityTeslaCoil extends TileEntity {
 public boolean empty=true,owner; public int toggles,charges,lowToggles,redstoneToggles; public boolean export,low,inverted,hostile; public int hostileToggles;
 public boolean toggleHostileMode(EntityPlayer p){hostileToggles++;hostile=!hostile;return true;} public boolean isHostileMode(){return hostile;}
 public boolean linked; public boolean hasTwoBlockMachineData(){return linked;}
 public boolean isEmptyForRemoval(){return empty;}
 public boolean toggleEnergyExport(EntityPlayer p){toggles++;export=!export;return true;}
 public boolean isEnergyExport(){return export;} public boolean isLowPower(){return low;} public boolean isRedstoneInverted(){return inverted;}
 public boolean toggleLowPower(EntityPlayer p){lowToggles++;low=!low;return true;}
 public boolean toggleRedstoneInverted(EntityPlayer p){redstoneToggles++;inverted=!inverted;return true;}
 public boolean chargeHeldItem(EntityPlayer p){charges++;return true;}
 public void setOwner(EntityPlayer p){owner=p!=null;}
}
