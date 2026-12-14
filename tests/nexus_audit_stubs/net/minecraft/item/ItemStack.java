package net.minecraft.item;
public class ItemStack {
 public final Item item;public int stackSize,meta;public boolean tagged;
 public ItemStack(Item i,int n,int m){item=i;stackSize=n;meta=m;}
 public Item getItem(){return item;} public int getItemDamage(){return meta;}
 public boolean hasTagCompound(){return tagged;} public int getMaxStackSize(){return item.limit;}
}
