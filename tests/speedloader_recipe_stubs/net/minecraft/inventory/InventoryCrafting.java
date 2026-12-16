package net.minecraft.inventory;
import net.minecraft.item.ItemStack;
public class InventoryCrafting {
 public ItemStack[] items; public InventoryCrafting(int size){items=new ItemStack[size];}
 public int getSizeInventory(){return items.length;} public ItemStack getStackInSlot(int slot){return items[slot];}
}
