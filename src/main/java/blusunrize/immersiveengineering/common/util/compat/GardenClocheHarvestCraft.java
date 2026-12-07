package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Optional 1.7.10 HarvestCraft crops, resolved by registry names without linking the mod. */
public final class GardenClocheHarvestCraft
{
    private GardenClocheHarvestCraft() {}
    // Known farmland crops in the 1.7.10g source; non-farmland crops are deliberately excluded.
    private static final String[] CROPS={
        "artichoke", "asparagus", "bambooshoot", "barley", "bean", "beet",
        "bellpepper", "blackberry", "blueberry", "broccoli", "brusselsprout", "cabbage",
        "candleberry", "cantaloupe", "cauliflower", "celery", "chilipepper", "corn",
        "cotton", "cucumber", "eggplant", "garlic", "ginger", "grape",
        "kiwi", "leek", "lettuce", "oats", "okra", "onion",
        "parsnip", "peanut", "peas", "pineapple", "radish", "raspberry",
        "rhubarb", "rutabaga", "rye", "scallion", "soybean", "spiceleaf",
        "spinach", "strawberry", "sweetpotato", "tomato", "turnip", "wintersquash",
        "zucchini"
    };
    public static int registerCrops()
    {
        int registered=0;
        for(String name:CROPS) if(register(name,name,new ItemStack(Blocks.dirt))) registered++;
        // In HarvestCraft 1.7.10g the seed and crop/food registry stems differ.
        if(register("tea","tealeaf",new ItemStack(Blocks.dirt))) registered++;
        if(register("coffee","coffeebean",new ItemStack(Blocks.dirt))) registered++;
        if(register("mustard","mustardseeds",new ItemStack(Blocks.dirt))) registered++;
        // These two BlockPamCrop variants require sand and logs respectively.
        if(register("cactusfruit","cactusfruit",new ItemStack(Blocks.sand,1,OreDictionary.WILDCARD_VALUE))) registered++;
        if(register("whitemushroom","whitemushroom",new ItemStack(Blocks.log,1,OreDictionary.WILDCARD_VALUE))) registered++;
        return registered;
    }
    private static boolean register(String seedName,String cropName,ItemStack soil)
    {
        ItemStack seed=GameRegistry.findItemStack("harvestcraft",seedName+"seedItem",1);
        ItemStack food=GameRegistry.findItemStack("harvestcraft",cropName+"Item",3);
        Block plant=GameRegistry.findBlock("harvestcraft","pam"+cropName+"Crop");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || food==null || food.getItem()==null
                || food.stackSize!=3 || food.getMaxStackSize()<3 || plant==null || plant==Blocks.air) return false;
        GardenClocheRecipe.register(seed,soil,new ItemStack[]{food,seed},plant,7);
        return true;
    }
}
