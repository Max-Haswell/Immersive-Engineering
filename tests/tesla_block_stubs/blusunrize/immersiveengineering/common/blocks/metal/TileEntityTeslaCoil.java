package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityTeslaCoil extends TileEntity {
 public boolean empty=true,owner; public int toggles,charges;
 public boolean isEmptyForRemoval(){return empty;}
 public boolean toggleEnergyExport(EntityPlayer p){toggles++;return true;}
 public boolean chargeHeldItem(EntityPlayer p){charges++;return true;}
 public void setOwner(EntityPlayer p){owner=p!=null;}
}
