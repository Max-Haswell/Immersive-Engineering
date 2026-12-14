package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Upstream Ender IO variants that use whole ender pearls or obsidian blocks. */
public final class EnderIOArcRecipes {
    private EnderIOArcRecipes() {}
    private static List<ItemStack> ores(String name) {
        if(!OreDictionary.doesOreNameExist(name))return null;
        List<ItemStack> entries=OreDictionary.getOres(name);
        if(entries==null || entries.isEmpty())return null;
        for(ItemStack stack:entries)if(stack==null || stack.getItem()==null || stack.stackSize<=0)return null;
        return entries;
    }
    private static boolean add(String outputName,String inputName,ItemStack[] additives,int time) {
        List<ItemStack> outputChoices=ores(outputName), inputs=ores(inputName);
        if(outputChoices==null || inputs==null)return false;
        ItemStack output=IEApi.getPreferredOreStack(outputName);
        if(output==null || output.getItem()==null || output.stackSize<=0)return false;
        for(ItemStack additive:additives)if(additive==null || additive.getItem()==null || additive.stackSize<=0)return false;
        for(ItemStack input:inputs) {
            ItemStack[] sample=new ItemStack[additives.length];
            for(int i=0;i<sample.length;i++)sample[i]=additives[i].copy();
            if(ArcFurnaceRecipe.findRecipe(input.copy(),sample)!=null)return false;
        }
        output=output.copy();output.stackSize=1;
        Object[] ingredients=new Object[additives.length];
        for(int i=0;i<ingredients.length;i++)ingredients[i]=additives[i].copy();
        ArcFurnaceRecipe.addRecipe(output,inputName,null,time,512,ingredients).setSpecialRecipeType("Alloying");
        return true;
    }
    public static int register() {
        int count=0;
        ItemStack pearl=new ItemStack(Items.ender_pearl);
        if(add("ingotPhasedGold","ingotEnergeticAlloy",new ItemStack[]{pearl},200))count++;
        if(add("ingotPhasedGold","dustEnergeticAlloy",new ItemStack[]{pearl},200))count++;
        if(add("ingotPhasedIron","ingotIron",new ItemStack[]{pearl},200))count++;
        if(add("ingotPhasedIron","dustIron",new ItemStack[]{pearl},200))count++;
        List<ItemStack> coal=ores("dustCoal");
        if(coal!=null) {
            // The coal ingredient remains ore-dictionary based, as in the original recipe.
            if(addDark("ingotIron",coal))count++;
            if(addDark("dustIron",coal))count++;
        }
        return count;
    }
    private static boolean addDark(String inputName,List<ItemStack> coal) {
        List<ItemStack> inputs=ores(inputName), outputs=ores("ingotDarkSteel");
        if(inputs==null || outputs==null)return false;
        ItemStack output=IEApi.getPreferredOreStack("ingotDarkSteel"), obsidian=new ItemStack(Blocks.obsidian);
        if(output==null || output.getItem()==null || output.stackSize<=0 || obsidian.getItem()==null)return false;
        for(ItemStack input:inputs)for(ItemStack c:coal)
            if(ArcFurnaceRecipe.findRecipe(input.copy(),new ItemStack[]{c.copy(),obsidian.copy()})!=null)return false;
        output=output.copy();output.stackSize=1;
        ArcFurnaceRecipe.addRecipe(output,inputName,null,400,512,"dustCoal",obsidian).setSpecialRecipeType("Alloying");
        return true;
    }
}
