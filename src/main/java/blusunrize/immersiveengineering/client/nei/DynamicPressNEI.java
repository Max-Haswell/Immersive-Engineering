package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.DynamicPressPacking;
import blusunrize.immersiveengineering.common.crafting.PortedPressPackingRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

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
    /** Bounded reverse lookup: only conversions proven reversible by the machine. */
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
        return results;
    }
}
