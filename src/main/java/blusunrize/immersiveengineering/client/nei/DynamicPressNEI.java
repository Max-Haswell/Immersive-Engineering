package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.DynamicPressPacking;
import blusunrize.immersiveengineering.common.crafting.PortedPressPackingRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList;

/** On-demand usage lookup, without adding dynamic recipes to the global registry. */
public final class DynamicPressNEI {
    private DynamicPressNEI() {}
    public static List<MetalPressRecipe> usages(World world,ItemStack ingredient) {
        List<MetalPressRecipe> result=new ArrayList<MetalPressRecipe>();
        if(world==null || ingredient==null || ingredient.getItem()==null || IEContent.itemMold==null)return result;
        for(int meta=PortedPressPackingRecipes.PACK_FOUR;meta<=PortedPressPackingRecipes.UNPACK;meta++) {
            ItemStack mold=new ItemStack(IEContent.itemMold,1,meta);
            if(MetalPressRecipe.findRecipe(mold,ingredient,false)!=null)continue;
            MetalPressRecipe recipe=DynamicPressPacking.find(world,mold,ingredient,false);
            if(recipe!=null)result.add(recipe);
        }
        return result;
    }
    private static boolean matches(ItemStack a,ItemStack b) {
        return a!=null && b!=null && a.getItem()==b.getItem() && a.getItemDamage()==b.getItemDamage()
                && ItemStack.areItemStackTagsEqual(a,b);
    }
    private static MetalPressRecipe registeredOrDynamic(World world,ItemStack mold,ItemStack input) {
        return DynamicPressPacking.findAfterRegistered(world,mold,input,false);
    }
    private static void addDynamic(World world,List<MetalPressRecipe> out,ItemStack mold,ItemStack input,ItemStack wanted) {
        if(MetalPressRecipe.findRecipe(mold,input,false)!=null)return;
        MetalPressRecipe recipe=DynamicPressPacking.find(world,mold,input,false);
        if(recipe==null || !matches(recipe.output,wanted))return;
        for(MetalPressRecipe previous:out)
            if(previous.input instanceof ItemStack && recipe.input instanceof ItemStack
                    && previous.inputSize==recipe.inputSize && matches((ItemStack)previous.input,(ItemStack)recipe.input)
                    && matches(previous.output,recipe.output))return;
        out.add(recipe);
    }
    /** Discover some dynamic recipes when viewing a packing/unpacking mold in NEI. */
    public static List<MetalPressRecipe> moldUsages(World world,ItemStack mold) {
        List<MetalPressRecipe> results=new ArrayList<MetalPressRecipe>();
        if(world==null || mold==null || mold.getItem()!=IEContent.itemMold || mold.stackSize<=0 || mold.hasTagCompound()
                || mold.getItemDamage()<PortedPressPackingRecipes.PACK_FOUR || mold.getItemDamage()>PortedPressPackingRecipes.UNPACK)return results;
        ArrayList<ItemStack> seen=new ArrayList<ItemStack>();int scanned=0;
        try {
            for(Object entry:CraftingManager.getInstance().getRecipeList()) {
                if(++scanned>4096 || seen.size()>=16)break;
                Object[] inputs=staticInputs(entry);
                if(inputs==null)continue;
                int required=mold.getItemDamage()==PortedPressPackingRecipes.PACK_FOUR?4:
                        mold.getItemDamage()==PortedPressPackingRecipes.PACK_NINE?9:1;
                int occupied=0;Object first=null;
                for(Object input:inputs)if(input!=null){occupied++;if(first==null)first=input;}
                if(occupied!=required)continue;
                if(first instanceof ItemStack)probeMold(world,results,mold,(ItemStack)first,seen);
                else if(first instanceof List) {
                    int examined=0;for(Object option:(List<?>)first) {
                        if(++examined>32 || seen.size()>=16)break;
                        if(option instanceof ItemStack)probeMold(world,results,mold,(ItemStack)option,seen);
                    }
                }
            }
        } catch(RuntimeException ignored) { /* The already verified entries are still usable. */ }
        return results;
    }
    private static void probeMold(World world,List<MetalPressRecipe> results,ItemStack mold,ItemStack input,List<ItemStack> seen) {
        if(input==null || input.getItem()==null || input.stackSize<=0 || input.getItemDamage()<0
                || input.getItemDamage()==OreDictionary.WILDCARD_VALUE || seen.size()>=16)return;
        for(ItemStack previous:seen)if(matches(previous,input))return;
        ItemStack probe=input.copy();probe.stackSize=1;seen.add(probe.copy());
        if(MetalPressRecipe.findRecipe(mold,probe,false)!=null)return;
        MetalPressRecipe recipe=DynamicPressPacking.find(world,mold,probe,false);
        if(recipe!=null)results.add(recipe);
    }
    private static Object[] staticInputs(Object entry) {
        if(!(entry instanceof IRecipe))return null;
        Class<?> type=entry.getClass();
        if(type==ShapedRecipes.class)return ((ShapedRecipes)entry).recipeItems;
        if(type==ShapelessRecipes.class)return ((ShapelessRecipes)entry).recipeItems.toArray();
        if(type==ShapedOreRecipe.class || type==RecipeShapedArrayList.class)return ((ShapedOreRecipe)entry).getInput();
        if(type==ShapelessOreRecipe.class)return ((ShapelessOreRecipe)entry).getInput().toArray();
        return null;
    }
    /** Probe a bounded set of static crafting inputs, then verify against the actual press. */
    private static void packingResults(World world,List<MetalPressRecipe> results,ItemStack wanted) {
        ArrayList<ItemStack> seen=new ArrayList<ItemStack>();
        int scanned=0;
        try {
            for(Object entry:CraftingManager.getInstance().getRecipeList()) {
                if(++scanned>4096 || seen.size()>=16)break;
                Object[] inputs=staticInputs(entry);
                if(inputs==null || !matches(((IRecipe)entry).getRecipeOutput(),wanted))continue;
                // Any successful homogeneous recipe must use an item accepted by its first nonempty slot.
                Object first=null;for(Object slot:inputs)if(slot!=null){first=slot;break;}
                if(first instanceof ItemStack)probePacking(world,results,wanted,(ItemStack)first,seen);
                else if(first instanceof List) {
                    int examined=0;
                    for(Object option:(List<?>)first) {
                        if(++examined>32 || seen.size()>=16)break;
                        if(option instanceof ItemStack)probePacking(world,results,wanted,(ItemStack)option,seen);
                    }
                }
            }
        } catch(RuntimeException ignored) { /* Keep the recipes already established by actual machine probes. */ }
    }
    private static void probePacking(World world,List<MetalPressRecipe> results,ItemStack wanted,ItemStack input,List<ItemStack> seen) {
        if(input==null || input.getItem()==null || input.stackSize<=0 || input.getItemDamage()<0 || input.getItemDamage()==OreDictionary.WILDCARD_VALUE || seen.size()>=16)return;
        for(ItemStack old:seen)if(matches(old,input))return;
        ItemStack probe=input.copy();probe.stackSize=1;seen.add(probe.copy());
        for(int meta=PortedPressPackingRecipes.PACK_FOUR;meta<=PortedPressPackingRecipes.PACK_NINE;meta++)
            addDynamic(world,results,new ItemStack(IEContent.itemMold,1,meta),probe,wanted);
    }
    /** Reversible reverse lookup plus bounded static-input probing for packing. */
    public static List<MetalPressRecipe> results(World world,ItemStack output) {
        List<MetalPressRecipe> results=new ArrayList<MetalPressRecipe>();
        if(world==null || output==null || output.getItem()==null || output.stackSize<=0 || IEContent.itemMold==null)return results;
        ItemStack probe=output.copy();probe.stackSize=1;
        ItemStack unpackMold=new ItemStack(IEContent.itemMold,1,PortedPressPackingRecipes.UNPACK);
        MetalPressRecipe unpack=registeredOrDynamic(world,unpackMold,probe);
        if(unpack!=null && unpack.output!=null && (unpack.output.stackSize==4 || unpack.output.stackSize==9)) {
            int meta=unpack.output.stackSize==4?PortedPressPackingRecipes.PACK_FOUR:PortedPressPackingRecipes.PACK_NINE;
            addDynamic(world,results,new ItemStack(IEContent.itemMold,1,meta),unpack.output,probe);
        }
        for(int meta=PortedPressPackingRecipes.PACK_FOUR;meta<=PortedPressPackingRecipes.PACK_NINE;meta++) {
            ItemStack mold=new ItemStack(IEContent.itemMold,1,meta);
            MetalPressRecipe packed=registeredOrDynamic(world,mold,probe);
            if(packed!=null && packed.output!=null && packed.output.stackSize==1)
                addDynamic(world,results,unpackMold,packed.output,probe);
        }
        packingResults(world,results,output);
        return results;
    }
}
