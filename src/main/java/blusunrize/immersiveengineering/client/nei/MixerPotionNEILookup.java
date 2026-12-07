package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Viewer-only mapping; never registers vanilla bottles as Forge fluid containers. */
public final class MixerPotionNEILookup
{
    private MixerPotionNEILookup() {}
    public static FluidStack fluidForBottle(ItemStack stack)
    {
        // Custom NBT may override potion effects, so do not misrepresent it as a known fluid.
        if (stack==null || stack.getItem()!=Items.potionitem || stack.hasTagCompound()) return null;
        int meta=stack.getItemDamage();
        if (meta==0) return FluidRegistry.WATER==null ? null : new FluidStack(FluidRegistry.WATER,250);
        if (meta<0 || meta>=Short.MAX_VALUE || IEContent.fluidMixerPotion==null) return null;
        NBTTagCompound tag=new NBTTagCompound(); tag.setInteger("IEPotionMeta",meta);
        return new FluidStack(IEContent.fluidMixerPotion,250,tag);
    }
}
