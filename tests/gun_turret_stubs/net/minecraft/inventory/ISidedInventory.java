package net.minecraft.inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
public interface ISidedInventory extends IInventory {
 int getSizeInventory(); ItemStack getStackInSlot(int slot); ItemStack decrStackSize(int slot,int amount); ItemStack getStackInSlotOnClosing(int slot);
 void setInventorySlotContents(int slot,ItemStack stack); String getInventoryName(); boolean hasCustomInventoryName(); int getInventoryStackLimit();
 boolean isUseableByPlayer(EntityPlayer player); void openInventory(); void closeInventory(); boolean isItemValidForSlot(int slot,ItemStack stack);
 int[] getAccessibleSlotsFromSide(int side); boolean canInsertItem(int slot,ItemStack stack,int side); boolean canExtractItem(int slot,ItemStack stack,int side);
}
