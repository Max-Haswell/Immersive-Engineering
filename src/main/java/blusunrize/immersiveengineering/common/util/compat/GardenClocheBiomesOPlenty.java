package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Optional Biomes O' Plenty 1.7.10 crops. */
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
    /** Approximate renewable bamboo and fruit harvests, without placing blocks in the world. */
    public static int registerExtras()
    {
        String mod="BiomesOPlenty";
        int count=0;
        Block bamboo=GameRegistry.findBlock(mod,"bamboo");
        ItemStack stalk=GameRegistry.findItemStack(mod,"bamboo",1);
        ItemStack harvest=GameRegistry.findItemStack(mod,"bamboo",2);
        if(bamboo!=null && bamboo!=Blocks.air && valid(stalk,1) && valid(harvest,2))
        {
            GardenClocheRecipe recipe=GardenClocheRecipe.createStackedGrowthRecipe(stalk,new ItemStack(Blocks.dirt),new ItemStack[]{harvest},bamboo,bamboo,100,66);
            if(GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.withRenderStyle(recipe,GardenClocheRecipe.RenderStyle.THIN_STACK))) count++;
        }
        Block saplings=GameRegistry.findBlock(mod,"saplings");
        ItemStack seed=GameRegistry.findItemStack(mod,"saplings",1);
        if(saplings!=null && saplings!=Blocks.air && valid(seed,1))
        {
            ItemStack appleSeed=seed.copy(); appleSeed.setItemDamage(0);
            GardenClocheRecipe apple=GardenClocheRecipe.createGrowthRecipe(appleSeed,new ItemStack(Blocks.dirt),new ItemStack[]{new ItemStack(Items.apple,2)},saplings,0,100,0);
            if(GardenClocheRecipe.registerConcreteIfAbsent(apple)) count++;
            ItemStack fruit=GameRegistry.findItemStack(mod,"food",2);
            if(valid(fruit,2))
            {
                ItemStack persimmonSeed=seed.copy(); persimmonSeed.setItemDamage(15);
                fruit=fruit.copy(); fruit.setItemDamage(8);
                if(fruit.getMaxStackSize()<fruit.stackSize) return count;
                GardenClocheRecipe persimmon=GardenClocheRecipe.createGrowthRecipe(persimmonSeed,new ItemStack(Blocks.dirt),new ItemStack[]{fruit},saplings,15,100,0);
                if(GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.withRenderStages(persimmon,15,15,1))) count++;
            }
        }
        return count;
    }
    private static boolean valid(ItemStack stack,int count)
    { return stack!=null && stack.getItem()!=null && stack.stackSize==count && stack.getMaxStackSize()>=count; }
    public static boolean register()
    {
        ItemStack seed=GameRegistry.findItemStack("BiomesOPlenty","turnipSeeds",1);
        ItemStack food=GameRegistry.findItemStack("BiomesOPlenty","food",2);
        Block plant=GameRegistry.findBlock("BiomesOPlenty","turnip");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || food==null || food.getItem()==null
                || food.stackSize!=2 || food.getMaxStackSize()<2 || plant==null || plant==Blocks.air) return false;
        food=food.copy(); food.setItemDamage(11);
        if(food.getMaxStackSize()<food.stackSize)return false;
        return GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.createRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{food,seed},plant,7));
    }
}
