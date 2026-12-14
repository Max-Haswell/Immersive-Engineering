package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Upstream honey and honeydew processing, using late-registered 1.7.10 ore groups. */
public final class ForestryHoneyRecipes {
    private ForestryHoneyRecipes() {}
    private static boolean add(String name,Fluid honey) {
        if(!OreDictionary.doesOreNameExist(name))return false;
        List<ItemStack> entries=OreDictionary.getOres(name);
        if(entries==null || entries.isEmpty())return false;
        for(ItemStack stack:entries)
            if(stack==null || stack.getItem()==null || stack.stackSize<=0 || DieselHandler.findSqueezerRecipe(stack)!=null)return false;
        DieselHandler.addSqueezerRecipe(name,80,new FluidStack(honey,100),null);
        return true;
    }
    public static int register() {
        Fluid honey=FluidRegistry.getFluid("for.honey");
        if(honey==null)return 0;
        int count=0;
        if(add("dropHoney",honey))count++;
        if(add("dropHoneydew",honey))count++;
        return count;
    }
}
