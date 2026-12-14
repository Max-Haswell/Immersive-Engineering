package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import net.minecraft.item.ItemStack;

/** Verify an entire displayed output before the vanilla container gives it to the cursor. */
public final class BlueprintOutputGuard {
    private BlueprintOutputGuard() {}
    public static boolean valid(BlueprintCraftingRecipe recipe,ItemStack shown,ItemStack[] inventory,ItemStack[] stored) {
        if(recipe==null || recipe.output==null || shown==null || inventory==null || inventory.length<6 || stored==null || stored.length<6)return false;
        ItemStack output=recipe.output;
        if(output.getItem()==null || shown.getItem()!=output.getItem() || shown.getItemDamage()!=output.getItemDamage()
                || !ItemStack.areItemStackTagsEqual(output,shown) || output.stackSize<=0 || shown.stackSize<=0
                || shown.stackSize>Math.min(64,shown.getMaxStackSize()) || shown.stackSize%output.stackSize!=0)return false;
        for(int i=0;i<6;i++)if(!ItemStack.areItemStacksEqual(inventory[i],stored[i]))return false;
        ItemStack[] inputs=new ItemStack[6];System.arraycopy(inventory,0,inputs,0,6);
        return recipe.getMaxCrafted(inputs)>=shown.stackSize/output.stackSize;
    }
}
