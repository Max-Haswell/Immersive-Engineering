package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityAutoWorkbench {
 public boolean allowed=true,modify=true,inverted,export,output=true;
 public boolean isAutoOutputEnabled(){return output;} public void setClientAutoOutputEnabled(boolean b){output=b;} public boolean toggleAutoOutput(EntityPlayer p){if(!allowed || !modify || p==null)return false;output=!output;return true;}
 public boolean isEnergyExport(){return export;} public void setClientEnergyExport(boolean v){export=v;} public boolean toggleEnergyExport(EntityPlayer p){if(!allowed || !modify || p==null)return false;export=!export;return true;}
 public boolean isRedstoneInverted(){return inverted;} public void setClientRedstoneInverted(boolean v){inverted=v;} public boolean toggleRedstoneInverted(EntityPlayer p){if(!allowed || !modify || p==null)return false;inverted=!inverted;return true;}
 public boolean canAccessContainer(EntityPlayer p){return p!=null && allowed;}
 public boolean canModifyInventory(){return modify;} public boolean canModifyInventoryForPlayer(EntityPlayer p){return p!=null && allowed && modify;}
 public boolean isItemValidForSlot(int slot,ItemStack stack){return stack!=null && (slot!=0 || stack.blueprint);}
 public boolean cycleRecipe(EntityPlayer p,int dir){return true;} public boolean cycleRecipe(EntityPlayer p,int dir,Object c){return p.openContainer==c && cycleRecipe(p,dir); }
 public boolean selectRecipe(EntityPlayer p,int index){return true;} public boolean selectRecipe(EntityPlayer p,int index,Object c){return p.openContainer==c && selectRecipe(p,index); }
 public boolean chargeHeldItem(EntityPlayer p){return true;}
 public int getStoredEnergy(){return 0;} public int getProgress(){return 0;} public int getSelectedRecipe(){return -1;}
 public void setClientEnergy(int n){} public void setClientProgress(int n){} public void setClientRecipe(int n){}
}
