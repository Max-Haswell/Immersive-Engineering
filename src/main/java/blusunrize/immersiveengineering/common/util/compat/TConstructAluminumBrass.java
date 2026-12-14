package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Retry the original aluminum-brass alloy after all 1.7.10 materials have registered. */
public final class TConstructAluminumBrass {
    private TConstructAluminumBrass() {}
    private static List<ItemStack> ores(String name) {
        if(!OreDictionary.doesOreNameExist(name))return null;
        List<ItemStack> list=OreDictionary.getOres(name);
        // Bound conflict checks and fail closed on invalid externally registered materials.
        if(list==null || list.isEmpty() || list.size()>8)return null;
        for(ItemStack stack:list)if(stack==null || stack.getItem()==null || stack.stackSize<=0)return null;
        return list;
    }
    private static boolean add(String inputName,String dustName,ItemStack output) {
        List<ItemStack> inputs=ores(inputName), dusts=ores(dustName);
        if(inputs==null || dusts==null)return false;
        for(ItemStack input:inputs)for(ItemStack a:dusts)for(ItemStack b:dusts)for(ItemStack c:dusts)
            if(ArcFurnaceRecipe.findRecipe(input.copy(),new ItemStack[]{a.copy(),b.copy(),c.copy()})!=null)return false;
        ArcFurnaceRecipe.addRecipe(output.copy(),inputName,null,100,512,dustName,dustName,dustName).setSpecialRecipeType("Alloying");
        return true;
    }
    public static int register() {
        if(ores("ingotAluminumBrass")==null)return 0;
        ItemStack output=IEApi.getPreferredOreStack("ingotAluminumBrass");
        if(output==null || output.getItem()==null || output.stackSize<=0 || output.getMaxStackSize()<4)return 0;
        output=output.copy();output.stackSize=4;
        int n=0;
        for(String input:new String[]{"ingotCopper","dustCopper"})
            for(String dust:new String[]{"dustAluminum","dustAluminium"})
                if(add(input,dust,output))n++;
        return n;
    }
}
