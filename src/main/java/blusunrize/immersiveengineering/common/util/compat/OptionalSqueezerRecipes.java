package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.IEContent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Optional 1.12 squeezer recipes adapted to the 1.7.10 processing time API. */
public final class OptionalSqueezerRecipes
{
    private OptionalSqueezerRecipes() {}
    /** A valid existing recipe has priority, including other mods' OreDictionary matches. */
    public static boolean registerCanola()
    {
        Fluid oil=FluidRegistry.getFluid("canolaoil");
        if(oil==null || !OreDictionary.doesOreNameExist("cropCanola"))return false;
        List<ItemStack> crops=OreDictionary.getOres("cropCanola");
        if(crops==null || crops.isEmpty())return false;
        for(ItemStack crop:crops)
            if(crop==null || crop.getItem()==null || crop.stackSize<=0 || DieselHandler.findSqueezerRecipe(crop)!=null)return false;
        DieselHandler.addSqueezerRecipe("cropCanola",80,new FluidStack(oil,80),null);
        return true;
    }
    /** EFR's beetroot seed replaces the vanilla 1.12 item missing in 1.7.10. */
    public static boolean registerBeetroot()
    {
        if(IEContent.fluidPlantoil==null)return false;
        ItemStack seed=GameRegistry.findItemStack("etfuturum","beetroot_seeds",1);
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || DieselHandler.findSqueezerRecipe(seed)!=null)return false;
        DieselHandler.addSqueezerRecipe(seed.copy(),80,new FluidStack(IEContent.fluidPlantoil,60),null);
        return true;
    }
}
