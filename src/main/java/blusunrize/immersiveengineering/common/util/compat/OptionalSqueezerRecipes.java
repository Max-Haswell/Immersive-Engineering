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
        boolean conflict=false;
        for(ItemStack crop:crops) {
            if(crop==null || crop.getItem()==null || crop.stackSize<=0)return false;
            if(DieselHandler.findSqueezerRecipe(crop)!=null)conflict=true;
        }
        if(!conflict) {
            DieselHandler.addSqueezerRecipe("cropCanola",80,new FluidStack(oil,80),null);
            return true;
        }
        // Do not shadow an existing recipe for one member of a shared ore group.
        // Register remaining exact variants separately; unknown wildcard variants
        // and tagged inputs are skipped rather than guessing another mod's rules.
        boolean added=false;
        for(ItemStack crop:crops) {
            if(crop.hasTagCompound() || crop.getItemDamage()==OreDictionary.WILDCARD_VALUE
                    || DieselHandler.findSqueezerRecipe(crop)!=null)continue;
            ItemStack exact=crop.copy();exact.stackSize=1;
            DieselHandler.addSqueezerRecipe(exact,80,new FluidStack(oil,80),null);
            added=true;
        }
        return added;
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
