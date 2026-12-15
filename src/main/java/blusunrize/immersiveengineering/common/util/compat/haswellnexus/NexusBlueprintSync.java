package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import net.minecraft.item.ItemStack;

/** Preserve the blueprint category, order and ingredient quantities. */
public final class NexusBlueprintSync {
    private NexusBlueprintSync() {}
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(String key:BlueprintCraftingRecipe.recipeList.keySet()) {
            List<BlueprintCraftingRecipe> list=BlueprintCraftingRecipe.recipeList.get(key);
            for(int i=0;i<list.size();i++) {
                BlueprintCraftingRecipe old=list.get(i);
                if(old==null || old.getClass()!=BlueprintCraftingRecipe.class || old.inputs==null)continue;
                ItemStack out=mapping.isSource(old.output)?mapping.replacement(old.output):old.output;
                if(mapping.isSource(old.output) && out==null)continue;
                Object[] inputs=old.inputs.clone();boolean updated=out!=old.output;
                for(int j=0;j<inputs.length;j++) {
                    if(!(inputs[j] instanceof ItemStack)) {
                        Object alternative=NexusInputAlternatives.extend(mapping,inputs[j]);
                        if(alternative!=inputs[j]){inputs[j]=alternative;updated=true;}
                        continue;
                    }
                    ItemStack stack=(ItemStack)inputs[j];
                    // Lists represent one unit in blueprint allocation.
                    if(stack.stackSize!=1 || !mapping.isSource(stack))continue;
                    ItemStack other=mapping.replacement(stack);if(other==null)continue;
                    ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();alternatives.add(stack.copy());alternatives.add(other);
                    inputs[j]=alternatives;updated=true;
                }
                if(!updated)continue;
                boolean valid=true;for(Object in:inputs)if(in==null)valid=false;
                if(!valid)continue;
                list.set(i,new BlueprintCraftingRecipe(out,inputs));changed++;
            }
        }
        return changed;
    }
}
