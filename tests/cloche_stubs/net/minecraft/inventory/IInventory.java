package net.minecraft.inventory;
import net.minecraft.item.ItemStack;
public interface IInventory {
    int getSizeInventory();
    ItemStack getStackInSlot(int slot);
    int getInventoryStackLimit();
    boolean isItemValidForSlot(int slot, ItemStack stack);
    void setInventorySlotContents(int slot, ItemStack stack);
    void markDirty();
}
