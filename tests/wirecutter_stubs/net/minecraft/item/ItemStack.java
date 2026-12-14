package net.minecraft.item;
public class ItemStack {
 public Object item=new Object(); public int stackSize=1,damage=1,used; public String other="preserved";
 public Object getItem(){return item;} public int getItemDamage(){return damage;}
 public ItemStack copy(){ItemStack s=new ItemStack();s.item=item;s.stackSize=stackSize;s.damage=damage;s.used=used;s.other=other;return s;}
}
