/* Basic 1.7.10 adaptation of IE 1.12.2's MixerPotionHelper. */
package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** One basic vanilla transition. Potion metadata is stored on the fluid stack. */
public final class MixerPotionRecipe
{
    private MixerPotionRecipe() {}
    public static boolean register(Fluid potion)
    {
        if (potion==null || FluidRegistry.WATER==null) return false;
        ItemStack wart=new ItemStack(Items.nether_wart);
        String effect=wart.getItem().getPotionEffect(wart);
        if (effect==null) return false;
        int meta=PotionHelper.applyIngredient(0,effect);
        if (meta<=0 || meta>Short.MAX_VALUE) return false;
        NBTTagCompound tag=new NBTTagCompound(); tag.setInteger("IEPotionMeta",meta);
        FluidStack result=new FluidStack(potion,1000,tag);
        MixerRecipe.addRecipe(result,new FluidStack(FluidRegistry.WATER,1000),new Object[]{wart},6400);
        BottlingMachineRecipe.addRecipe(new ItemStack(Items.potionitem,1,meta),new ItemStack(Items.glass_bottle),new FluidStack(potion,250,(NBTTagCompound)tag.copy()));
        return true;
    }
}
