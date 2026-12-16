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
                ArrayList<Object> inputs=new ArrayList<Object>();boolean updated=out!=old.output,valid=true;
                for(int j=0;j<old.inputs.length;j++) {
                    Object in=old.inputs[j];
                    if(in==null){valid=false;break;}
                    if(!(in instanceof ItemStack)) {
                        Object alternative=NexusInputAlternatives.extend(mapping,in);
                        inputs.add(alternative);if(alternative!=in)updated=true;
                        continue;
                    }
                    ItemStack stack=(ItemStack)in;
                    // A list consumes one unit. Split a bounded exact count into repeated
                    // alternatives so both mixed and original inputs retain the same cost.
                    int remainingSlots=old.inputs.length-j-1;
                    if(!mapping.isSource(stack) || stack.stackSize<=0 || stack.stackSize>64
                            || inputs.size()+stack.stackSize+remainingSlots>64) { inputs.add(in);continue; }
                    ItemStack unit=stack.copy();unit.stackSize=1;
                    ItemStack other=mapping.replacement(unit);
                    if(other==null){inputs.add(in);continue;}
                    ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();alternatives.add(unit);alternatives.add(other);
                    // Shared identity lets formatted blueprint displays aggregate the count.
                    for(int amount=0;amount<stack.stackSize;amount++)inputs.add(alternatives);
                    updated=true;
                }
                if(!valid || !updated)continue;
                list.set(i,new BlueprintCraftingRecipe(out,inputs.toArray(new Object[inputs.size()])));changed++;
            }
        }
        return changed;
    }
}
