package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Sweet berries are optional in Et Futurum Requiem's configuration. */
public final class GardenClocheEtFuturum {
    private GardenClocheEtFuturum() {}
    /** Additional independent, optional EFR crops; do not place blocks in the world. */
    public static int registerExtras() {
        int count=0;
        if(single("glow_berries_item","cave_vine",new ItemStack(Blocks.stone),1,1,0)) count++;
        if(single("weeping_vines","weeping_vines",new ItemStack(Blocks.netherrack),1,0,66)) count++;
        if(single("twisting_vines","twisting_vines",new ItemStack(Blocks.netherrack),1,0,66)) count++;
        ItemStack seed=GameRegistry.findItemStack("etfuturum","bamboo",1);
        ItemStack product=GameRegistry.findItemStack("etfuturum","bamboo",2);
        Block plant=GameRegistry.findBlock("etfuturum","bamboo");
        if(valid(seed,1) && valid(product,2) && plant!=null && plant!=Blocks.air
                && GardenClocheRecipe.registerRecipe(GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.createStackedGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{product},plant,plant,100,66),GardenClocheRecipe.RenderStyle.THIN_STACK))) count++;
        return count;
    }
    private static boolean valid(ItemStack stack,int count) {
        return stack!=null && stack.getItem()!=null && stack.stackSize==count && stack.getMaxStackSize()>=count;
    }
    private static boolean single(String item,String block,ItemStack soil,int outputCount,int maxStage,int reset) {
        ItemStack seed=GameRegistry.findItemStack("etfuturum",item,1);
        ItemStack output=GameRegistry.findItemStack("etfuturum",item,outputCount);
        Block plant=GameRegistry.findBlock("etfuturum",block);
        if(!valid(seed,1) || !valid(output,outputCount) || plant==null || plant==Blocks.air) return false;
        GardenClocheRecipe recipe=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{output},plant,maxStage,100,reset);
        if(!"twisting_vines".equals(item)) recipe=GardenClocheRecipe.withRenderStyle(recipe,GardenClocheRecipe.RenderStyle.HANGING);
        return GardenClocheRecipe.registerRecipe(recipe);
    }
    public static boolean register() {
        ItemStack seed=GameRegistry.findItemStack("etfuturum","sweet_berries",1);
        ItemStack output=GameRegistry.findItemStack("etfuturum","sweet_berries",2);
        Block bush=GameRegistry.findBlock("etfuturum","sweet_berry_bush");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || output==null || output.getItem()==null || output.stackSize!=2 || output.getMaxStackSize()<2 || bush==null || bush==Blocks.air) return false;
        return GardenClocheRecipe.registerRecipe(GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.createGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{output},bush,3,100,33),GardenClocheRecipe.RenderStyle.BUSH));
    }
}
