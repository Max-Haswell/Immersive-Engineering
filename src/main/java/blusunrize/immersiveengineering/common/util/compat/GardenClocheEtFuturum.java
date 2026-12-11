package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Sweet berries are optional in Et Futurum Requiem's configuration. */
public final class GardenClocheEtFuturum {
    private GardenClocheEtFuturum() {}
    public static boolean register() {
        ItemStack seed=GameRegistry.findItemStack("etfuturum","sweet_berries",1);
        ItemStack output=GameRegistry.findItemStack("etfuturum","sweet_berries",2);
        Block bush=GameRegistry.findBlock("etfuturum","sweet_berry_bush");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || output==null || output.getItem()==null || output.stackSize!=2 || output.getMaxStackSize()<2 || bush==null || bush==Blocks.air) return false;
        return GardenClocheRecipe.registerRecipe(GardenClocheRecipe.createGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{output},bush,3,100,33));
    }
}
