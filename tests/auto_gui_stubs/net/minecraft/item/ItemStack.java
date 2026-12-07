package net.minecraft.item;
public class ItemStack {
 public int stackSize=1; public boolean blueprint;
 public ItemStack copy(){ItemStack s=new ItemStack();s.stackSize=stackSize;s.blueprint=blueprint;return s;}
}
