package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** A saved snapshot tying paid growth to its actual inputs and harvest. */
public final class GardenClocheProgressKey
{
    private GardenClocheProgressKey() {}
    public static NBTTagCompound create(ItemStack seed, ItemStack soil, ItemStack[] harvest, boolean stem)
    { return create(seed,soil,harvest,stem,100,0); }
    public static NBTTagCompound create(ItemStack seed, ItemStack soil, ItemStack[] harvest, boolean stem, int growthPercent, int resetPercent)
    { return create(seed,soil,harvest,stem,growthPercent,resetPercent,1); }
    public static NBTTagCompound create(ItemStack seed, ItemStack soil, ItemStack[] harvest, boolean stem, int growthPercent, int resetPercent,int divisor)
    { return create(seed,soil,harvest,stem,growthPercent,resetPercent,divisor,true); }
    public static NBTTagCompound create(ItemStack seed, ItemStack soil, ItemStack[] harvest, boolean stem, int growthPercent, int resetPercent,int divisor,boolean fertilizerEffective)
    {
        if (seed==null || soil==null || seed.getItem()==null || soil.getItem()==null || seed.stackSize<=0 || soil.stackSize<=0
                || divisor<1 || divisor>1000 || harvest==null || harvest.length==0 || harvest.length>4 || growthPercent<25 || growthPercent>400 || resetPercent<0 || resetPercent>99) return null;
        NBTTagCompound key=new NBTTagCompound();
        key.setTag("seed",seed.copy().writeToNBT(new NBTTagCompound()));
        key.setTag("soil",soil.copy().writeToNBT(new NBTTagCompound()));
        key.setInteger("count",harvest.length); key.setBoolean("stem",stem);
        // Keep old default snapshots byte-for-byte compatible with existing worlds.
        if(growthPercent!=100 || resetPercent!=0)
        { key.setInteger("cropGrowth",growthPercent); key.setInteger("cropReset",resetPercent); }
        if(divisor!=1) key.setInteger("growthDivisor",divisor);
        if(!fertilizerEffective) key.setBoolean("ignoreFertilizer",true);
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
