package blusunrize.immersiveengineering.client.nei;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.item.ItemStack;

/** A recipe is listed once even when several inputs match the searched item. */
public final class ArcRecipeUsage {
    private ArcRecipeUsage() {}
    public static boolean matches(ArcFurnaceRecipe recipe,ItemStack ingredient) {
        if(recipe==null || recipe.input==null || ingredient==null)return false;
        if(Utils.stackMatchesObject(ingredient,recipe.input))return true;
        if(recipe.additives!=null)for(Object additive:recipe.additives)
            if(Utils.stackMatchesObject(ingredient,additive))return true;
        return false;
    }
}
