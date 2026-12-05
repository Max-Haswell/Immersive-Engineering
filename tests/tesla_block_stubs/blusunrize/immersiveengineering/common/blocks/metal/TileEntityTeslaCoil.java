package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityTeslaCoil extends TileEntity {
 public boolean empty=true,owner; public int toggles;
 public boolean isEmptyForRemoval(){return empty;}
 public boolean toggleEnergyExport(EntityPlayer p){toggles++;return true;}
 public void setOwner(EntityPlayer p){owner=p!=null;}
}
