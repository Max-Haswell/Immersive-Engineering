package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Do not merge unrelated or differently tagged products into the same slot. */
public final class ArcOutputSafety {
    private ArcOutputSafety() {}
    public static boolean valid(ItemStack stack) {
        return stack!=null && stack.getItem()!=null && stack.stackSize>0 && stack.getMaxStackSize()>0
                && stack.stackSize<=stack.getMaxStackSize();
    }
    public static boolean compatible(ItemStack existing,ItemStack product) {
        return valid(product) && (existing==null || (valid(existing)
                && OreDictionary.itemMatches(existing,product,false) && ItemStack.areItemStackTagsEqual(existing,product)));
    }
    public static boolean fits(ItemStack existing,ItemStack product) {
        return compatible(existing,product) && (existing==null
                || (long)existing.stackSize+product.stackSize<=Math.min(existing.getMaxStackSize(),product.getMaxStackSize()));
    }
}
