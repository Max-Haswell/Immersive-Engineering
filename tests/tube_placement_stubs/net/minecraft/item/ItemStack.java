package net.minecraft.item;
import net.minecraft.nbt.NBTTagCompound;
public class ItemStack {
 public int stackSize=1; private NBTTagCompound tag;
 public ItemStack copy(){ItemStack s=new ItemStack();s.stackSize=stackSize;s.tag=tag;return s;}
 public static boolean areItemStacksEqual(ItemStack a,ItemStack b){return a==b || (a!=null && b!=null && a.stackSize==b.stackSize && a.tag==b.tag);}
 public boolean hasTagCompound(){return tag!=null;} public NBTTagCompound getTagCompound(){return tag;}
 public void setTagCompound(NBTTagCompound n){tag=n;}
}
