package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.ComparableItemStack;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import net.minecraft.item.ItemStack;

/** Adapt fixed press recipes in place without changing their priority or mold keys. */
public final class NexusPressSync {
    private NexusPressSync() {}
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(ComparableItemStack key:MetalPressRecipe.recipeList.keySet()) {
            List<MetalPressRecipe> recipes=MetalPressRecipe.recipeList.get(key);
            for(int i=0;i<recipes.size();i++) {
                MetalPressRecipe old=recipes.get(i);
                if(old==null || old.getClass()!=MetalPressRecipe.class || old.mold==null || old.mold.stack==null)continue;
                boolean replaceOutput=mapping.isSource(old.output);
                boolean extendInput=old.input instanceof ItemStack && mapping.isSource((ItemStack)old.input);
                Object extendedList=NexusInputAlternatives.extend(mapping,old.input);
                if(!replaceOutput && !extendInput && extendedList==old.input)continue;
                ItemStack output=replaceOutput?mapping.replacement(old.output):old.output;
                ItemStack alternative=extendInput?mapping.replacement((ItemStack)old.input):null;
                if((replaceOutput && output==null) || (extendInput && alternative==null) || old.inputSize<=0)continue;
                Object input=extendedList;
                if(extendInput) {
                    ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();
                    alternatives.add(((ItemStack)old.input).copy());alternatives.add(alternative);
                    input=alternatives;
                }
                MetalPressRecipe replacement=new MetalPressRecipe(output,input,old.mold.stack.copy(),old.energy).setInputSize(old.inputSize);
                replacement.mold.useNBT=old.mold.useNBT;
                replacement.mold.ignoreOreDict=old.mold.ignoreOreDict;
                replacement.mold.oreID=old.mold.oreID;
                recipes.set(i,replacement);changed++;
            }
        }
        return changed;
    }
}
