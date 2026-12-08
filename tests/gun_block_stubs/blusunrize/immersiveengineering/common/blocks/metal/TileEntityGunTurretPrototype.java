package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityGunTurretPrototype extends TileEntity {
 public boolean empty=true,owner,enabled,export; public int toggles,exports,inversions;
 public boolean exchangeAmmo(EntityPlayer p){return true;} public boolean chargeHeldItem(EntityPlayer p){return true;}
 public boolean canAccessGui(EntityPlayer p){return p!=null && p.edit;}
 public boolean isEmptyForRemoval(){return empty;}
 public boolean toggleEnabled(EntityPlayer p){toggles++;enabled=!enabled;return true;}
 public boolean toggleExport(EntityPlayer p){exports++;export=!export;return true;}
 public boolean toggleRange(EntityPlayer p){return true;} public boolean isShortRange(){return true;}
 public boolean toggleRedstoneInverted(EntityPlayer p){inversions++;return true;} public boolean isRedstoneInverted(){return true;}
 public boolean isEnabled(){return enabled;} public boolean isExport(){return export;}
 public void setOwner(EntityPlayer p){owner=p!=null;}
}
