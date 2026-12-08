package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.item.ItemStack;
public class TileEntityGunTurretPrototype {
 public boolean allowed=true,enabled,export,range,inverted;public int energy;
 public boolean canAccessGui(EntityPlayer p){return allowed && p!=null;}
 public boolean isItemValidForSlot(int i,ItemStack s){return i==0 && s!=null && s.blueprint;}
 public boolean toggleEnabled(EntityPlayer p){if(!canAccessGui(p))return false;enabled=!enabled;return true;}
 public boolean toggleExport(EntityPlayer p){if(!canAccessGui(p))return false;export=!export;return true;}
 public boolean toggleRange(EntityPlayer p){if(!canAccessGui(p))return false;range=!range;return true;}
 public boolean toggleRedstoneInverted(EntityPlayer p){if(!canAccessGui(p) || enabled)return false;inverted=!inverted;return true;}
 public int getGuiEnergy(){return energy;}public int getGuiFlags(){return (enabled?1:0)|(export?2:0)|(range?4:0)|(inverted?8:0);}
 public void setClientGuiEnergy(int n){energy=n;}public void setClientGuiFlags(int n){enabled=(n&1)!=0;export=(n&2)!=0;range=(n&4)!=0;inverted=(n&8)!=0;}
}
