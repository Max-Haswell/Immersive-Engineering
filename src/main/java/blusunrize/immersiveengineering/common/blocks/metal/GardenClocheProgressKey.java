package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** A saved snapshot tying paid growth to its actual inputs and harvest. */
public final class GardenClocheProgressKey
{
    private GardenClocheProgressKey() {}
    public static NBTTagCompound create(ItemStack seed, ItemStack soil, ItemStack[] harvest, boolean stem)
    {
        if (seed==null || soil==null || seed.getItem()==null || soil.getItem()==null || seed.stackSize<=0 || soil.stackSize<=0
                || harvest==null || harvest.length==0 || harvest.length>4) return null;
        NBTTagCompound key=new NBTTagCompound();
        key.setTag("seed",seed.copy().writeToNBT(new NBTTagCompound()));
        key.setTag("soil",soil.copy().writeToNBT(new NBTTagCompound()));
        key.setInteger("count",harvest.length); key.setBoolean("stem",stem);
        for(int i=0;i<harvest.length;i++)
        {
            ItemStack result=harvest[i];
            if(result==null || result.getItem()==null || result.stackSize<=0) return null;
            key.setTag("output"+i,result.copy().writeToNBT(new NBTTagCompound()));
        }
        return key;
    }
    public static boolean same(NBTTagCompound a,NBTTagCompound b) { return a!=null && b!=null && a.equals(b); }
}
