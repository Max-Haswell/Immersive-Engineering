package net.minecraft.item;
import net.minecraft.nbt.NBTTagCompound;
public class ItemStack {
 public int stackSize=1; private NBTTagCompound tag;
 public boolean hasTagCompound(){return tag!=null;} public NBTTagCompound getTagCompound(){return tag;}
 public void setTagCompound(NBTTagCompound n){tag=n;}
}
