package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import net.minecraft.item.ItemStack;

/** Late-IE blueprints, adapted to this version's existing item and block metadata. */
public final class PortedBlueprintRecipes {
    private PortedBlueprintRecipes() {}
    public static void registerElectronics(ItemStack tube,ItemStack board,ItemStack copperCoil,ItemStack insulatingGlass) {
        BlueprintCraftingRecipe.addRecipe("components",tube,"blockGlass","plateNickel",copperCoil,"dustRedstone");
        BlueprintCraftingRecipe.addRecipe("components",board,insulatingGlass,"plateCopper","electronTube","electronTube");
    }
    /** The wirecutter is a consumed ingredient, as in the later blueprint recipe. */
    public static void registerMolds(ItemStack moldItem,ItemStack wirecutter) {
        for(int meta=0;meta<8;meta++) {
            ItemStack output=moldItem.copy(); output.setItemDamage(meta);
            BlueprintCraftingRecipe.addRecipe("molds",output,"plateSteel","plateSteel","plateSteel","plateSteel","plateSteel",wirecutter.copy());
        }
    }
}
