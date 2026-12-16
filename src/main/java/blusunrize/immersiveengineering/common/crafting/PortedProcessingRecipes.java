package blusunrize.immersiveengineering.common.crafting;

import java.util.List;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** 1.12 processing recipes adapted to the 1.7.10 registries and machine APIs. */
public final class PortedProcessingRecipes {
    private PortedProcessingRecipes() {}
    private static boolean valid(ItemStack stack) {
        return stack!=null && stack.getItem()!=null && stack.stackSize>0;
    }
    private static boolean addCrusher(String ore,ItemStack output,int energy,String secondary,float chance) {
        if(!valid(output) || !OreDictionary.doesOreNameExist(ore))return false;
        List<ItemStack> inputs=OreDictionary.getOres(ore);
        if(inputs==null || inputs.isEmpty())return false;
        boolean conflict=false;
        for(ItemStack input:inputs) {
            if(!valid(input))return false;
            if(CrusherRecipe.findRecipe(input)!=null)conflict=true;
        }
        if(!conflict) { createCrusher(ore,output,energy,secondary,chance);return true; }
        // Preserve earlier recipes, but do not suppress unrelated exact members.
        boolean added=false;
        for(ItemStack input:inputs) {
            if(input.hasTagCompound() || input.getItemDamage()==OreDictionary.WILDCARD_VALUE
                    || CrusherRecipe.findRecipe(input)!=null)continue;
            ItemStack exact=input.copy();exact.stackSize=1;
            createCrusher(exact,output.copy(),energy,secondary,chance);added=true;
        }
        return added;
    }
    private static void createCrusher(Object input,ItemStack output,int energy,String secondary,float chance) {
        CrusherRecipe recipe=CrusherRecipe.addRecipe(output,input,energy);
        if(secondary!=null && OreDictionary.doesOreNameExist(secondary)) {
            List<ItemStack> options=OreDictionary.getOres(secondary);
            if(options!=null && !options.isEmpty()) {
                boolean allValid=true;
                for(ItemStack option:options)if(!valid(option))allValid=false;
                if(allValid)recipe.addToSecondaryOutput(secondary,chance);
            }
        }
    }
    public static int registerCrusher() {
        if(IEContent.itemMetal==null)return 0;
        int count=0;
        if(addCrusher("itemSlag",new ItemStack(Blocks.sand),1600,null,0))count++;
        if(addCrusher("sandstone",new ItemStack(Blocks.sand,2,0),1600,"dustSaltpeter",.5f))count++;
        if(addCrusher("blockClay",new ItemStack(Items.clay_ball,4,0),1600,null,0))count++;
        if(addCrusher("blockFuelCoke",new ItemStack(IEContent.itemMetal,9,17),4800,null,0))count++;
        return count;
    }
    /** Conditional blood recipe; existing squeezer recipes retain priority. */
    public static boolean registerBlood() {
        Fluid blood=FluidRegistry.getFluid("blood");
        ItemStack input=new ItemStack(Items.rotten_flesh),output=new ItemStack(Items.leather);
        if(blood==null || !valid(input) || !valid(output) || DieselHandler.findSqueezerRecipe(input)!=null)return false;
        DieselHandler.addSqueezerRecipe(input,80,new FluidStack(blood,5),output);
        return true;
    }
    /** A half-worn graphite electrode from four graphite ingots, using the existing rod mold. */
    public static boolean registerElectrode() {
        if(IEContent.itemMold==null || IEContent.itemGraphiteElectrode==null || !OreDictionary.doesOreNameExist("ingotHOPGraphite"))return false;
        List<ItemStack> inputs=OreDictionary.getOres("ingotHOPGraphite");
        if(inputs==null || inputs.isEmpty())return false;
        ItemStack mold=new ItemStack(IEContent.itemMold,1,2);
        for(ItemStack input:inputs)
            if(!valid(input) || MetalPressRecipe.findRecipe(mold,input,false)!=null)return false;
        int damage=Config.getInt("arcfurnace_electrodeDamage");
        if(damage<=1)return false;
        ItemStack output=new ItemStack(IEContent.itemGraphiteElectrode);
        ItemNBTHelper.setInt(output,"graphDmg",damage/2);
        MetalPressRecipe.addRecipe(output,"ingotHOPGraphite",mold,4800).setInputSize(4);
        return true;
    }
}
