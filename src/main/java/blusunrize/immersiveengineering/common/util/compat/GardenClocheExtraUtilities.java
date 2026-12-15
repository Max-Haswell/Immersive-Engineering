package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Registry-only adaptation for Extra Utilities 1.2.13's Ender Lily. */
public final class GardenClocheExtraUtilities
{
    private GardenClocheExtraUtilities() {}
    public static boolean register()
    {
        Block plant=GameRegistry.findBlock("ExtraUtilities","plant/ender_lilly");
        ItemStack seed=GameRegistry.findItemStack("ExtraUtilities","plant/ender_lilly",1);
        if(plant==null || plant==Blocks.air || seed==null || seed.getItem()==null || seed.stackSize!=1) return false;
        GardenClocheRecipe base=GardenClocheRecipe.createRecipe(seed,new ItemStack(Blocks.end_stone),
                new ItemStack[]{new ItemStack(Items.ender_pearl)},plant,7);
        GardenClocheRecipe recipe=GardenClocheRecipe.withFertilizerEffect(GardenClocheRecipe.withGrowthDivisor(base,250),false);
        return GardenClocheRecipe.registerConcreteIfAbsent(recipe);
    }
}
