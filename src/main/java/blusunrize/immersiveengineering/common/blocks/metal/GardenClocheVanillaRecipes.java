package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Vanilla cocoa recipe, registered on both sides during initialization. */
public final class GardenClocheVanillaRecipes
{
    private GardenClocheVanillaRecipes() {}
    /** Optional EFR components are independently nullable when disabled. */
    public static boolean registerChorus(ItemStack flower, ItemStack endStone, ItemStack fruit, Block stem, Block top)
    {
        if (flower == null || flower.getItem() == null || endStone == null || endStone.getItem() == null
                || fruit == null || fruit.getItem() == null || flower.stackSize!=1 || endStone.stackSize!=1
                || fruit.stackSize<=0 || fruit.stackSize>fruit.getMaxStackSize()
                || flower.getItemDamage()<0 || endStone.getItemDamage()<0 || fruit.getItemDamage()<0
                || flower.getItemDamage()>=OreDictionary.WILDCARD_VALUE || endStone.getItemDamage()>=OreDictionary.WILDCARD_VALUE || fruit.getItemDamage()>=OreDictionary.WILDCARD_VALUE
                || stem == null || top == null) return false;
        return GardenClocheRecipe.registerConcreteIfAbsent(
                GardenClocheRecipe.createStackedGrowthRecipe(flower,endStone,new ItemStack[]{fruit},stem,top,100,0));
    }
    public static void registerCocoa(ItemStack cocoa, ItemStack jungleLog, Block cocoaPlant)
    {
        if (cocoa == null || jungleLog == null || cocoaPlant == null) throw new IllegalArgumentException("Missing cocoa recipe");
        ItemStack output=cocoa.copy(); output.stackSize=3;
        GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.createRecipe(cocoa,jungleLog,new ItemStack[]{output},cocoaPlant,2));
    }
}
