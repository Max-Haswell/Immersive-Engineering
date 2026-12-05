package net.minecraft.entity.player;
import net.minecraft.item.ItemStack;
public class InventoryPlayer {
 public int currentItem; public ItemStack[] items=new ItemStack[9]; public int dirty;
 public void setInventorySlotContents(int slot,ItemStack stack){items[slot]=stack;}
 public void markDirty(){dirty++;}
}
