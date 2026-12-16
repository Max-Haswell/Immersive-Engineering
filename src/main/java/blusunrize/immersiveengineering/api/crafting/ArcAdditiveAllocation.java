package blusunrize.immersiveengineering.api.crafting;

import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.item.ItemStack;

/** Detached, bounded allocation for overlapping arc furnace additive alternatives. */
public final class ArcAdditiveAllocation {
    private ArcAdditiveAllocation() {}
    public static int[] plan(Object[] ingredients,ItemStack[] slots) {
        return plan(ingredients,slots,null);
    }
    /** Explicit counts are used for alternative lists that consume more than one. */
    public static int[] plan(Object[] ingredients,ItemStack[] slots,int[] counts) {
        if(ingredients==null || slots==null || ingredients.length>64 || slots.length>64
                || (counts!=null && counts.length!=ingredients.length))return null;
        int[] required=new int[ingredients.length],available=new int[slots.length];
        boolean[][] matches=new boolean[ingredients.length][slots.length];
        for(int j=0;j<slots.length;j++) {
            ItemStack stack=slots[j];
            if(stack!=null && stack.getItem()!=null && stack.stackSize>0)available[j]=stack.stackSize;
        }
        for(int i=0;i<ingredients.length;i++) {
            Object ingredient=ingredients[i];
            if(ingredient==null)return null;
            if(ingredient instanceof ItemStack) {
                ItemStack stack=(ItemStack)ingredient;
                if(stack.getItem()==null || stack.stackSize<=0)return null;
                required[i]=stack.stackSize;
            } else required[i]=1;
            if(counts!=null)required[i]=counts[i];
            if(required[i]<=0)return null;
            for(int j=0;j<slots.length;j++)
                if(available[j]>0)matches[i][j]=ApiUtils.stackMatchesObject(slots[j],ingredient);
        }
        return MixerIngredientAllocation.allocate(required,available,matches);
    }
}
