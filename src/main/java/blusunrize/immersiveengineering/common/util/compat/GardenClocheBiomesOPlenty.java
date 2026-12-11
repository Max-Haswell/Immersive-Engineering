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
    /** Six BOP mushroom subtypes on soil accepted by the 1.7.10 block. */
    public static int registerMushrooms()
    {
        int count=0;
        for(int meta=0;meta<6;meta++)
        {
            if(mushroom(meta,new ItemStack(Blocks.mycelium))) count++;
            if(mushroom(meta,new ItemStack(Blocks.dirt))) count++;
            if(mushroom(meta,new ItemStack(Blocks.dirt,1,1))) count++;
            if(mushroom(meta,new ItemStack(Blocks.dirt,1,2))) count++;
            if(mushroom(meta,new ItemStack(Blocks.grass))) count++;
        }
        if(mushroom(0,new ItemStack(Blocks.netherrack))) count++;
        if(mushroom(3,new ItemStack(Blocks.netherrack))) count++;
        if(mushroom(3,new ItemStack(Blocks.stone))) count++;
        if(mushroom(5,new ItemStack(Blocks.end_stone))) count++;
        return count;
    }
    private static boolean mushroom(int meta,ItemStack soil)
    { return GardenClocheMushroomCompat.register("BiomesOPlenty","mushrooms",meta,soil); }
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
