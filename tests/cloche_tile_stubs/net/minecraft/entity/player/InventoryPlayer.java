package net.minecraft.entity.player;
import net.minecraft.item.ItemStack;
public class InventoryPlayer {
 public Runnable hook; public int currentItem; public ItemStack[] items=new ItemStack[9]; public int dirty;
 public void setInventorySlotContents(int slot,ItemStack stack){items[slot]=stack;if(hook!=null)hook.run();}
 public void markDirty(){dirty++;}
}
