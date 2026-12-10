package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Optional turnip crop in Biomes O' Plenty 1.7.10. */
public final class GardenClocheBiomesOPlenty
{
    private GardenClocheBiomesOPlenty() {}
    public static boolean register()
    {
        ItemStack seed=GameRegistry.findItemStack("BiomesOPlenty","turnipSeeds",1);
        ItemStack food=GameRegistry.findItemStack("BiomesOPlenty","food",2);
        Block plant=GameRegistry.findBlock("BiomesOPlenty","turnip");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || food==null || food.getItem()==null
                || food.stackSize!=2 || food.getMaxStackSize()<2 || plant==null || plant==Blocks.air) return false;
        food=food.copy(); food.setItemDamage(11);
        GardenClocheRecipe.register(seed,new ItemStack(Blocks.dirt),new ItemStack[]{food,seed},plant,7);
        return true;
    }
}
