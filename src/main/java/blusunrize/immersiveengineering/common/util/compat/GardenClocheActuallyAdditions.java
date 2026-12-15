package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Registry-only adaptation of the 1.12 cloche integration for the 1.7.10 mod. */
public final class GardenClocheActuallyAdditions
{
    private static final String MOD="ActuallyAdditions";
    private GardenClocheActuallyAdditions() {}
    public static int register()
    {
        int count=0;
        if(crop("itemCoffeeSeed","blockCoffee",item("itemCoffeeBeans",3,0))) count++;
        if(crop("itemRiceSeed","blockRice",item("itemFood",2,16))) count++;
        if(crop("itemCanolaSeed","blockCanola",item("itemMisc",3,13))) count++;
        if(crop("itemFlaxSeed","blockFlax",new ItemStack(Items.string,4))) count++;
        ItemStack fertilizer=item("itemFertilizer",1,0);
        if(valid(fertilizer)) GardenClocheFertilizer.registerExactIfAbsent(fertilizer,1.25f);
        return count;
    }
    private static ItemStack item(String name,int amount,int metadata)
    {
        ItemStack stack=GameRegistry.findItemStack(MOD,name,amount);
        if(stack==null || stack.stackSize!=amount) return null;
        stack.setItemDamage(metadata);
        return stack;
    }
    private static boolean valid(ItemStack stack)
    { return stack!=null && stack.getItem()!=null && stack.stackSize>0 && stack.stackSize<=stack.getMaxStackSize(); }
    private static boolean crop(String seedName,String blockName,ItemStack output)
    {
        ItemStack seed=item(seedName,1,0);
        Block block=GameRegistry.findBlock(MOD,blockName);
        if(!valid(seed) || !valid(output) || block==null || block==Blocks.air) return false;
        return GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.createRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{output,seed},block,7));
    }
}
