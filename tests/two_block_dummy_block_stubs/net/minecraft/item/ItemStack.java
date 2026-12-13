package net.minecraft.item;
public class ItemStack {
 public Item item=new Item();public int stackSize=1,tag;
 public ItemStack(){} public ItemStack(net.minecraft.block.Block block,int size,int meta){item=Item.getItemFromBlock(block);stackSize=size;tag=meta;}
 public Item getItem(){return item;}
 public ItemStack copy(){ItemStack s=new ItemStack();s.item=item;s.stackSize=stackSize;s.tag=tag;return s;}
 public static boolean areItemStacksEqual(ItemStack a,ItemStack b){return a==b || (a!=null && b!=null && a.item==b.item && a.stackSize==b.stackSize && a.tag==b.tag);}
}
