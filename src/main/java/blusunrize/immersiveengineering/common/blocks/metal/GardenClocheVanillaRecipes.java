package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** Vanilla cocoa recipe, registered on both sides during initialization. */
public final class GardenClocheVanillaRecipes
{
    private GardenClocheVanillaRecipes() {}
    /** Optional EFR components are independently nullable when disabled. */
    public static boolean registerChorus(ItemStack flower, ItemStack endStone, ItemStack fruit, Block stem, Block top)
    {
        if (flower == null || flower.getItem() == null || endStone == null || endStone.getItem() == null
                || fruit == null || fruit.getItem() == null || stem == null || top == null) return false;
        GardenClocheRecipe.registerStacked(flower, endStone, new ItemStack[]{fruit}, stem, top);
        return true;
    }
    public static void registerCocoa(ItemStack cocoa, ItemStack jungleLog, Block cocoaPlant)
    {
        if (cocoa == null || jungleLog == null || cocoaPlant == null) throw new IllegalArgumentException("Missing cocoa recipe");
        ItemStack output=cocoa.copy(); output.stackSize=3;
        GardenClocheRecipe.register(cocoa,jungleLog,new ItemStack[]{output},cocoaPlant,2);
    }
}
