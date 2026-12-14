package net.minecraft.item;
public class ItemStack {
 public Object item;public int stackSize,damage;public int tag;
 public ItemStack(Object item){this(item,1,0);} public ItemStack(Object item,int n,int meta){this.item=item;stackSize=n;damage=meta;}
 public Object getItem(){return item;} public int getItemDamage(){return damage;} public void setItemDamage(int n){damage=n;}
 public int getMaxStackSize(){return 64;}
 public String getDisplayName(){return String.valueOf(item);}
 public ItemStack copy(){return new ItemStack(item,stackSize,damage);}
}
