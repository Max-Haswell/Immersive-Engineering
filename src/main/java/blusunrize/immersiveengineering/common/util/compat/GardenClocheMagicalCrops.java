package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Registry-only adapter for Magical Crops 4.0.0 public beta on 1.7.10. */
public final class GardenClocheMagicalCrops
{
    private static final String MOD="magicalcrops", PREFIX="magicalcrops_";
    private static final String[] TYPES={"Air","Coal","Dye","Earth","Fire","Nature","Minicio","Water",
            "Redstone","Glowstone","Obsidian","Nether","Iron","Gold","Lapis","Experience","Quartz",
            "Diamond","Emerald","Blaze","Creeper","Enderman","Ghast","Skeleton","Slime","Spider",
            "Wither","Chicken","Cow","Pig","Sheep",
            "Aluminium","Ardite","Cobalt","Copper","CertusQuartz","Lead","Nickel","Osmium","Peridot",
            "Ruby","Sapphire","Platinum","Rubber","Silver","Tin","Sulfur","Yellorite","Alumite","Blizz",
            "Bronze","Electrum","Enderium","Fluix","Invar","Lumium","Manasteel","Manyullyn","Saltpeter",
            "Signalum","Steel","Terrasteel"};
    private GardenClocheMagicalCrops() {}

    /** Disabled or absent entries and already registered inputs are skipped independently. */
    public static int register()
    {
        int count=0;
        for(String type:TYPES)
        {
            ItemStack seed=GameRegistry.findItemStack(MOD,PREFIX+type+"Seeds",1);
            ItemStack essence=GameRegistry.findItemStack(MOD,PREFIX+("Minicio".equals(type) ? "1Minicio" : type)+"Essence",1);
            Block crop=GameRegistry.findBlock(MOD,PREFIX+type+"Crop");
            if(!valid(seed) || !valid(essence) || crop==null || crop==Blocks.air) continue;
            // The source seed remains in the input. Output mirrors the later IE integration:
            // one essence, no additional seed, on ordinary dirt.
            ItemStack soil=new ItemStack(Blocks.dirt);
            synchronized(GardenClocheRecipe.class) {
                if(GardenClocheRecipe.find(seed,soil)==null && GardenClocheRecipe.registerRecipe(
                        GardenClocheRecipe.createRecipe(seed,soil,new ItemStack[]{essence},crop,7))) count++;
            }
        }
        return count;
    }
    private static boolean valid(ItemStack stack)
    { return stack!=null && stack.getItem()!=null && stack.stackSize==1 && stack.getMaxStackSize()>=1; }
}
