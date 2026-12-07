package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Viewer matching only; never inserts or drains items or fluids. */
public final class BottlingNEIMatches
{
    private BottlingNEIMatches() {}
    public static boolean output(BottlingMachineRecipe recipe,ItemStack result)
    {
        if (recipe==null || recipe.output==null || result==null) return false;
        // A custom potion's NBT can change its effects; do not show a vanilla recipe for it.
        return Utils.stackMatchesObject(result,recipe.output,result.getItem()==Items.potionitem);
    }
    public static boolean fluid(BottlingMachineRecipe recipe,FluidStack fluid)
    {
        return recipe!=null && recipe.fluidInput!=null && fluid!=null && recipe.fluidInput.isFluidEqual(fluid);
    }
    public static boolean usage(BottlingMachineRecipe recipe,ItemStack item,FluidStack registered,FluidStack potion)
    {
        return recipe!=null && item!=null && (Utils.stackMatchesObject(item,recipe.input)
                || fluid(recipe,registered) || fluid(recipe,potion));
    }
}
