package net.minecraft.item;
import net.minecraft.nbt.NBTTagCompound;
public class ItemStack {
 private Item item; public int stackSize,damage; private NBTTagCompound tag; public ItemStack[] rounds;
 public ItemStack(Item i,int n,int d){item=i;stackSize=n;damage=d;}
 public Item getItem(){return item;} public int getItemDamage(){return damage;} public int getMaxStackSize(){return item instanceof blusunrize.immersiveengineering.common.items.ItemRevolver?1:64;}
 public boolean hasTagCompound(){return tag!=null;} public NBTTagCompound getTagCompound(){return tag;} public void setTagCompound(NBTTagCompound n){tag=n;}
 public ItemStack copy(){ItemStack s=new ItemStack(item,stackSize,damage);s.tag=tag==null?null:tag.copy();return s;}
}
