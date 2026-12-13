package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityGunTurretPrototype extends TileEntity {
 public boolean empty=true,owner,enabled,export; public int toggles,exports,inversions;
 public static boolean isSupportedAmmo(net.minecraft.item.ItemStack s){return s!=null && s.stackSize>0 && s.getItem()==blusunrize.immersiveengineering.common.IEContent.itemBullet && (s.getItemDamage()==2 || s.getItemDamage()==3 || s.getItemDamage()==4 || s.getItemDamage()==6 || s.getItemDamage()==7 || s.getItemDamage()==8 || s.getItemDamage()==9) && !s.hasTagCompound();}
 public int exchanges; public boolean exchangeAmmo(EntityPlayer p){exchanges++;return true;} public boolean chargeHeldItem(EntityPlayer p){return true;}
 public boolean canAccessGui(EntityPlayer p){return p!=null && p.edit;}
 public boolean linked; public boolean hasTwoBlockMachineData(){return linked;}
 public boolean isEmptyForRemoval(){return empty;}
 public boolean toggleEnabled(EntityPlayer p){toggles++;enabled=!enabled;return true;}
 public boolean toggleExport(EntityPlayer p){exports++;export=!export;return true;}
 public boolean toggleRange(EntityPlayer p){return true;} public boolean isShortRange(){return true;}
 public boolean toggleRedstoneInverted(EntityPlayer p){inversions++;return true;} public boolean isRedstoneInverted(){return true;}
 public boolean isEnabled(){return enabled;} public boolean isExport(){return export;}
 public void setOwner(EntityPlayer p){owner=p!=null;}
}
