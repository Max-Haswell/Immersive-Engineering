package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** Vanilla cocoa recipe, registered on both sides during initialization. */
public final class GardenClocheVanillaRecipes
{
    private GardenClocheVanillaRecipes() {}
    public static void registerCocoa(ItemStack cocoa, ItemStack jungleLog, Block cocoaPlant)
    {
        if (cocoa == null || jungleLog == null || cocoaPlant == null) throw new IllegalArgumentException("Missing cocoa recipe");
        ItemStack output=cocoa.copy(); output.stackSize=3;
        GardenClocheRecipe.register(cocoa,jungleLog,new ItemStack[]{output},cocoaPlant,2);
    }
}
