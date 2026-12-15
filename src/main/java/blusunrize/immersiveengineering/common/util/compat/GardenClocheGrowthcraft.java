package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Each Growthcraft module owns its own namespace and can be installed independently. */
public final class GardenClocheGrowthcraft {
    private GardenClocheGrowthcraft() {}
    public static boolean rice() { return crop("Growthcraft|Rice","grc.rice","grc.rice", "grc.riceBlock",new ItemStack(Items.water_bucket),7,0); }
    public static boolean hops() { return crop("Growthcraft|Hops","grc.hopSeeds","grc.hops", "grc.hopVine",new ItemStack(Blocks.dirt),3,66); }
    public static boolean grapes() { return crop("Growthcraft|Grapes","grc.grapeSeeds","grc.grapes", "grc.grapeVine0",new ItemStack(Blocks.dirt),1,66); }
    public static boolean bamboo() {
        String mod="Growthcraft|Bamboo";
        ItemStack seed=GameRegistry.findItemStack(mod,"grc.bambooShootFood",1);
        ItemStack product=GameRegistry.findItemStack(mod,"grc.bamboo",2);
        Block stalk=GameRegistry.findBlock(mod,"grc.bambooStalk");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || product==null || product.getItem()==null || product.stackSize!=2 || product.getMaxStackSize()<2 || stalk==null || stalk==Blocks.air) return false;
        return addIfAbsent(seed,new ItemStack(Blocks.dirt),GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.createStackedGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{product},stalk,stalk,100,66),GardenClocheRecipe.RenderStyle.THIN_STACK));
    }
    public static int apples() {
        String mod="Growthcraft|Apples"; int count=0;
        Block sapling=GameRegistry.findBlock(mod,"grc.appleSapling");
        if(sapling==null || sapling==Blocks.air) return 0;
        for(String name:new String[]{"grc.appleSeeds","grc.appleSapling"}) {
            ItemStack seed=GameRegistry.findItemStack(mod,name,1);
            if(seed==null || seed.getItem()==null || seed.stackSize!=1) continue;
            GardenClocheRecipe recipe=GardenClocheRecipe.createGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{new ItemStack(Items.apple,2)},sapling,0,100,0);
            if(addIfAbsent(seed,new ItemStack(Blocks.dirt),recipe)) count++;
        }
        return count;
    }
    private static boolean crop(String mod,String seedName,String productName,String plantName,ItemStack soil,int maxStage,int reset) {
        ItemStack seed=GameRegistry.findItemStack(mod,seedName,1);
        ItemStack product=GameRegistry.findItemStack(mod,productName,2);
        Block plant=GameRegistry.findBlock(mod,plantName);
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || product==null || product.getItem()==null || product.stackSize!=2 || product.getMaxStackSize()<2 || plant==null || plant==Blocks.air) return false;
        GardenClocheRecipe recipe=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{product},plant,maxStage,100,reset);
        return addIfAbsent(seed,soil,recipe);
    }
    private static boolean addIfAbsent(ItemStack seed,ItemStack soil,GardenClocheRecipe recipe) {
        synchronized(GardenClocheRecipe.class) {
            return GardenClocheRecipe.find(seed,soil)==null && GardenClocheRecipe.registerRecipe(recipe);
        }
    }
}
