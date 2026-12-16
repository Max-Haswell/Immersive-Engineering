package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import net.minecraft.item.ItemStack;

/** Preserve each mixer's recipe object, fluid, energy and exact ingredient cost. */
public final class NexusMixerSync {
    private NexusMixerSync() {}
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(MixerRecipe recipe:MixerRecipe.getRecipes()) {
            Object[] ingredients=recipe.getIngredients();boolean updated=false;
            for(int i=0;i<ingredients.length;i++) {
                if(!(ingredients[i] instanceof ItemStack))continue;
                ItemStack source=(ItemStack)ingredients[i];
                if(!mapping.isSource(source) || source.hasTagCompound() || source.stackSize<=0)continue;
                ItemStack unit=source.copy();unit.stackSize=1;
                ItemStack target=mapping.replacement(unit);
                if(target!=null && recipe.addExactIngredientAlternative(i,source,target))updated=true;
            }
            if(updated)changed++;
        }
        return changed;
    }
}
