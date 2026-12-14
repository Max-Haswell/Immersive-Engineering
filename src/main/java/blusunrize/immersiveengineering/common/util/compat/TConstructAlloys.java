package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Manyullyn arc-furnace variants adapted to the 1.7.10 TConstruct ore names. */
public final class TConstructAlloys {
    private TConstructAlloys() {}
    private static List<ItemStack> ores(String name) {
        if(!OreDictionary.doesOreNameExist(name))return null;
        List<ItemStack> stacks=OreDictionary.getOres(name);
        if(stacks==null || stacks.isEmpty())return null;
        for(ItemStack stack:stacks)if(stack==null || stack.getItem()==null || stack.stackSize<=0)return null;
        return stacks;
    }
    private static boolean add(String inputName,String additiveName,ItemStack output) {
        List<ItemStack> inputs=ores(inputName), additives=ores(additiveName);
        if(inputs==null || additives==null)return false;
        // matches() may consume its arguments, so pass only copies to external recipe code.
        for(ItemStack input:inputs)for(ItemStack additive:additives)
            if(ArcFurnaceRecipe.findRecipe(input.copy(),new ItemStack[]{additive.copy()})!=null)return false;
        ArcFurnaceRecipe.addRecipe(output.copy(),inputName,null,200,512,additiveName).setSpecialRecipeType("Alloying");
        return true;
    }
    public static int register() {
        if(ores("ingotManyullyn")==null)return 0;
        ItemStack output=IEApi.getPreferredOreStack("ingotManyullyn");
        if(output==null || output.getItem()==null || output.stackSize<=0)return 0;
        output=output.copy();output.stackSize=1;
        int n=0;
        if(add("ingotCobalt","ingotArdite",output))n++;
        if(add("dustCobalt","ingotArdite",output))n++;
        if(add("ingotArdite","ingotCobalt",output))n++;
        if(add("dustArdite","ingotCobalt",output))n++;
        return n;
    }
}
