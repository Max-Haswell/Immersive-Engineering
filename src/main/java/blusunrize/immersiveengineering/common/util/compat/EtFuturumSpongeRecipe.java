package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Optional 1.7.10 adaptation of IE's dry sponge plus water bottling recipe. */
public final class EtFuturumSpongeRecipe
{
    private EtFuturumSpongeRecipe() {}
    public static int register()
    {
        if(FluidRegistry.WATER==null)return 0;
        ItemStack sponge=GameRegistry.findItemStack("etfuturum","sponge",1);
        if(sponge==null || sponge.getItem()==null || sponge.stackSize!=1 || sponge.getItemDamage()!=0)return 0;
        ItemStack wet=sponge.copy();wet.setItemDamage(1);
        FluidStack water=new FluidStack(FluidRegistry.WATER,1000);
        int count=0;
        for(ItemStack dry:new ItemStack[]{sponge,new ItemStack(Blocks.sponge)})
        {
            if(dry.getItem()==null || BottlingMachineRecipe.findRecipe(dry,water)!=null)continue;
            BottlingMachineRecipe.addRecipe(wet.copy(),dry.copy(),water.copy());count++;
        }
        return count;
    }
}
