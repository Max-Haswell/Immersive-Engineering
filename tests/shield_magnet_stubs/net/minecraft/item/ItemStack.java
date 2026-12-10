package net.minecraft.item;
public class ItemStack {
 public int stackSize=1; private Object item; private net.minecraft.nbt.NBTTagCompound tag;
 public ItemStack(Object i){item=i;} public Object getItem(){return item;}
 public boolean hasTagCompound(){return tag!=null;} public net.minecraft.nbt.NBTTagCompound getTagCompound(){return tag;}
 public void setTagCompound(net.minecraft.nbt.NBTTagCompound t){tag=t;}
}
