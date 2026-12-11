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
        MixerRecipe vanilla=MixerRecipe.addRecipe(output,input,new Object[]{"sand","sand",clayOne,gravelOne},3200);
        // Keep the exact vanilla fallback even if no mod registers it under gravel.
        MixerRecipe.addRecipe(output,input,new Object[]{"sand","sand",clayOne,"gravel"},3200);
        return vanilla;
    }
    /** Optional clay-fluid variant of the 1.12.2 TConstruct integration. */
    public static MixerRecipe registerClay(FluidStack clay, FluidStack concrete, ItemStack gravel)
    {
        if (clay==null || concrete==null || clay.getFluid()==null || concrete.getFluid()==null
                || clay.getFluid()==concrete.getFluid() || gravel==null || gravel.getItem()==null || gravel.stackSize<=0)
            return null;
        FluidStack input=clay.copy(), output=concrete.copy(); input.amount=500; output.amount=500;
        ItemStack gravelOne=gravel.copy(); gravelOne.stackSize=1;
        MixerRecipe vanilla=MixerRecipe.addRecipe(output,input,new Object[]{"sand","sand",gravelOne},3200);
        MixerRecipe.addRecipe(output,input,new Object[]{"sand","sand","gravel"},3200);
        return vanilla;
    }
}
