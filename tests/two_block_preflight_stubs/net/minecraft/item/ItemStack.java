package net.minecraft.item;
public class ItemStack {
 public Object item=new Object(); public int stackSize=1,tag;
 public Object getItem(){return item;}
 public ItemStack copy(){ItemStack s=new ItemStack();s.item=item;s.stackSize=stackSize;s.tag=tag;return s;}
 public static boolean areItemStacksEqual(ItemStack a,ItemStack b){return a!=null && b!=null && a.item==b.item && a.stackSize==b.stackSize && a.tag==b.tag;}
}
