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
}
