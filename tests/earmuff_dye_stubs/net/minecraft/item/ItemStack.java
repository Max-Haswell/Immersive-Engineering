package net.minecraft.item;
import java.util.HashMap;
public class ItemStack {
 public Item item;public int damage,stackSize;public String name="kept";public java.util.Map<String,Integer> nbt=new HashMap<String,Integer>();
 public ItemStack(Item i,int n,int d){item=i;stackSize=n;damage=d;}public Item getItem(){return item;}public int getItemDamage(){return damage;}public int getMaxStackSize(){return 64;}
 public ItemStack copy(){ItemStack s=new ItemStack(item,stackSize,damage);s.name=name;s.nbt.putAll(nbt);return s;}
}
