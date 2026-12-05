package net.minecraft.inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
public interface IInventory {
 int getSizeInventory(); ItemStack getStackInSlot(int slot); ItemStack decrStackSize(int slot,int amount); ItemStack getStackInSlotOnClosing(int slot);
 void setInventorySlotContents(int slot,ItemStack stack); String getInventoryName(); boolean hasCustomInventoryName(); int getInventoryStackLimit();
 boolean isUseableByPlayer(EntityPlayer player); void openInventory(); void closeInventory(); void markDirty(); boolean isItemValidForSlot(int slot,ItemStack stack);
}
