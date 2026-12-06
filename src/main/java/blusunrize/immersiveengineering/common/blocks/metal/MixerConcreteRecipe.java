/* Based on the mixer recipe from Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Register once during initialization; this does not place fluid in the world. */
public final class MixerConcreteRecipe
{
    private MixerConcreteRecipe() {}
    public static MixerRecipe register(FluidStack water, FluidStack concrete, ItemStack clay, ItemStack gravel)
    {
        if (water == null || concrete == null || water.getFluid() == null || concrete.getFluid() == null
                || clay == null || gravel == null) throw new IllegalArgumentException("Missing concrete recipe ingredient");
        FluidStack input=water.copy(), output=concrete.copy();
        input.amount=500; output.amount=500;
        ItemStack clayOne=clay.copy(), gravelOne=gravel.copy(); clayOne.stackSize=1; gravelOne.stackSize=1;
        return MixerRecipe.addRecipe(output,input,new Object[]{"sand","sand",clayOne,gravelOne},3200);
    }
}
