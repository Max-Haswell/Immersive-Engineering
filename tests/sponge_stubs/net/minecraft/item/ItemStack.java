package net.minecraft.item;
public class ItemStack {
 public Object item;public int stackSize,damage;public int tag;public int limit=64;public int sizeThreshold=0;
 public ItemStack(Object item){this(item,1,0);} public ItemStack(Object item,int n,int meta){this.item=item;stackSize=n;damage=meta;}
 public Object getItem(){return item;} public int getItemDamage(){return damage;} public void setItemDamage(int n){damage=n;}
 public int getMaxStackSize(){return sizeThreshold>0 && stackSize>sizeThreshold ? sizeThreshold : limit;} public boolean hasTagCompound(){return tag!=0;}
 public static boolean areItemStackTagsEqual(ItemStack a,ItemStack b){return a.tag==b.tag;}
 public String getDisplayName(){return String.valueOf(item);}
 public ItemStack copy(){ItemStack c=new ItemStack(item,stackSize,damage);c.tag=tag;c.limit=limit;c.sizeThreshold=sizeThreshold;return c;}
}
