package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityMixer {
 public boolean allowed=true,inverted,busy; public boolean canModifyInventory(EntityPlayer p){return p!=null && allowed && !busy;} public boolean canAccessContainer(EntityPlayer p){return p!=null && allowed;}
 public boolean toggleRedstoneInverted(EntityPlayer p){if(!allowed||p==null)return false;inverted=!inverted;return true;}
 public boolean isRedstoneInverted(){return inverted;} public void setClientRedstoneInverted(boolean b){inverted=b;}
 public boolean toggleEnergyExport(EntityPlayer p){return true;}public boolean toggleOutputAllFluids(EntityPlayer p){return true;}public boolean chargeHeldItem(EntityPlayer p){return true;}public boolean emptyHeldPotion(EntityPlayer p){return true;}public boolean fillHeldPotion(EntityPlayer p){return true;}
 public int getStoredEnergy(){return 0;}public int getDisplayProgress(){return 0;}public boolean isEnergyExport(){return false;}public boolean isOutputAllFluids(){return false;}
 public void setClientEnergy(int n){}public void setClientProgress(int n){}public void setClientEnergyExport(boolean v){}public void setClientOutputAllFluids(boolean v){}
}
