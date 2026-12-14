package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Independent optional 1.7.10 Thermal Expansion and Dynamics bottling recipes. */
public final class ThermalBottlingRecipes
{
    private ThermalBottlingRecipes() {}

    private static boolean add(Block input, int inMeta, Block output, int outMeta, Fluid fluid, int amount)
    {
        if(input==null || output==null || fluid==null || Item.getItemFromBlock(input)==null || Item.getItemFromBlock(output)==null)return false;
        ItemStack in=new ItemStack(input,1,inMeta),out=new ItemStack(output,1,outMeta);
        FluidStack liquid=new FluidStack(fluid,amount);
        // Preserve an existing recipe which would already match this input and amount.
        if(BottlingMachineRecipe.findRecipe(in,liquid)!=null)return false;
        BottlingMachineRecipe.addRecipe(out,in,liquid);
        return true;
    }

    public static int registerDynamics()
    {
        Block flux=GameRegistry.findBlock("ThermalDynamics","ThermalDynamics_0");
        Block item=GameRegistry.findBlock("ThermalDynamics","ThermalDynamics_32");
        Fluid red=FluidRegistry.getFluid("redstone"),glow=FluidRegistry.getFluid("glowstone"),cryo=FluidRegistry.getFluid("cryotheum");
        int n=0;
        if(add(flux,3,flux,2,red,200))n++;
        if(add(flux,5,flux,4,red,200))n++;
        if(add(flux,7,flux,6,cryo,500))n++;
        if(add(item,0,item,2,glow,200))n++;
        if(add(item,1,item,3,glow,200))n++;
        if(add(item,0,item,6,red,200))n++;
        if(add(item,1,item,7,red,200))n++;
        return n;
    }

    public static int registerExpansion()
    {
        Block frame=GameRegistry.findBlock("ThermalExpansion","Frame");
        Block light=GameRegistry.findBlock("ThermalExpansion","Light");
        Fluid red=FluidRegistry.getFluid("redstone"),ender=FluidRegistry.getFluid("ender"),glow=FluidRegistry.getFluid("glowstone");
        int n=0;
        if(add(frame,6,frame,7,red,4000))n++;
        if(add(frame,8,frame,9,red,4000))n++;
        if(add(frame,10,frame,11,ender,1000))n++;
        if(add(frame,12,light,0,glow,500))n++;
        return n;
    }
}
