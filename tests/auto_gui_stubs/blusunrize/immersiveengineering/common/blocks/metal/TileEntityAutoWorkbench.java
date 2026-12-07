package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
public class TileEntityAutoWorkbench {
 public boolean allowed=true,modify=true;
 public boolean canAccessContainer(EntityPlayer p){return p!=null && allowed;}
 public boolean canModifyInventory(){return modify;}
 public boolean isItemValidForSlot(int slot,ItemStack stack){return stack!=null && (slot!=0 || stack.blueprint);}
 public boolean cycleRecipe(EntityPlayer p,int dir){return true;}
 public boolean selectRecipe(EntityPlayer p,int index){return true;}
 public boolean chargeHeldItem(EntityPlayer p){return true;}
 public int getStoredEnergy(){return 0;} public int getProgress(){return 0;} public int getSelectedRecipe(){return -1;}
 public void setClientEnergy(int n){} public void setClientProgress(int n){} public void setClientRecipe(int n){}
}
