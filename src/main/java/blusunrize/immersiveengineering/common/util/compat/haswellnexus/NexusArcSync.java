package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.item.ItemStack;

/** Replaces only standard registered arc recipes, preserving their inputs and process properties. */
public final class NexusArcSync {
    private NexusArcSync() {}
    /** Add the matching exact Nexus item; recipe quantities are stored separately. */
    private static Object alternative(NexusStackMapping mapping,Object input) {
        if(!(input instanceof ItemStack))return NexusInputAlternatives.extend(mapping,input);
        ItemStack old=(ItemStack)input;
        if(!mapping.isSource(old))return input;
        ItemStack other=mapping.replacement(old);
        if(other==null)return input;
        ArrayList<ItemStack> result=new ArrayList<ItemStack>();result.add(old.copy());result.add(other);return result;
    }
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(int i=0;i<ArcFurnaceRecipe.recipeList.size();i++) {
            ArcFurnaceRecipe old=ArcFurnaceRecipe.recipeList.get(i);
            // Custom recipes may override matching or calculate outputs dynamically.
            if(old==null || old.getClass()!=ArcFurnaceRecipe.class)continue;
            boolean out=mapping.isSource(old.output),slag=mapping.isSource(old.slag);
            Object input=old.oreInputString!=null?old.oreInputString:alternative(mapping,old.input);
            Object[] additives=old.additives.clone();boolean changedInput=input!=old.input && old.oreInputString==null;
            for(int j=0;j<additives.length;j++) {
                Object updated=alternative(mapping,additives[j]);
                if(updated!=additives[j]){additives[j]=updated;changedInput=true;}
            }
            if(!out && !slag && !changedInput)continue;
            ItemStack output=out?mapping.replacement(old.output):old.output;
            ItemStack secondary=slag?mapping.replacement(old.slag):old.slag;
            if((out && output==null) || (slag && secondary==null))continue;
            ArcFurnaceRecipe replacement=new ArcFurnaceRecipe(output,input,secondary,old.time,old.energyPerTick,additives);
            if(replacement.input==null)continue;
            if(replacement.input instanceof ArrayList)replacement.setAlternativeInputSize(old.getInputSize());
            for(int j=0;j<replacement.additives.length;j++)
                if(replacement.additives[j] instanceof ArrayList)replacement.setAlternativeAdditiveSize(j,old.getAdditiveSize(j));
            replacement.specialRecipeType=old.specialRecipeType;
            ArcFurnaceRecipe.recipeList.set(i,replacement);
            changed++;
        }
        return changed;
    }
}
