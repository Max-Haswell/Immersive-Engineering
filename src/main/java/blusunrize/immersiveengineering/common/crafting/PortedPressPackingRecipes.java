package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Fixed vanilla subset of the later press's dynamic packing and unpacking molds. */
public final class PortedPressPackingRecipes {
    public static final int PACK_FOUR=5, PACK_NINE=6, UNPACK=7;
    private PortedPressPackingRecipes() {}
    private static boolean add(ItemStack input,ItemStack output,int moldMeta,int count) {
        if(input==null || input.getItem()==null || output==null || output.getItem()==null || IEContent.itemMold==null)return false;
        ItemStack mold=new ItemStack(IEContent.itemMold,1,moldMeta);
        if(MetalPressRecipe.findRecipe(mold,input,false)!=null)return false;
        MetalPressRecipe.addRecipe(output,input,mold,3200).setInputSize(count);
        return true;
    }
    private static int pair(ItemStack input,ItemStack block) {
        int count=0;
        if(add(input.copy(),block.copy(),PACK_NINE,9))count++;
        ItemStack output=input.copy();output.stackSize=9;
        if(add(block.copy(),output,UNPACK,1))count++;
        return count;
    }
    public static int register() {
        if(IEContent.itemMold==null)return 0;
        int n=0;
        n+=pair(new ItemStack(Items.iron_ingot),new ItemStack(Blocks.iron_block));
        n+=pair(new ItemStack(Items.gold_ingot),new ItemStack(Blocks.gold_block));
        n+=pair(new ItemStack(Items.diamond),new ItemStack(Blocks.diamond_block));
        n+=pair(new ItemStack(Items.emerald),new ItemStack(Blocks.emerald_block));
        n+=pair(new ItemStack(Items.redstone),new ItemStack(Blocks.redstone_block));
        n+=pair(new ItemStack(Items.dye,1,4),new ItemStack(Blocks.lapis_block));
        n+=pair(new ItemStack(Items.coal),new ItemStack(Blocks.coal_block));
        n+=pair(new ItemStack(Items.wheat),new ItemStack(Blocks.hay_block));
        n+=pair(new ItemStack(Items.gold_nugget),new ItemStack(Items.gold_ingot));
        // IE's own two-way storage recipes have the same ingot and block metadata.
        if(IEContent.itemMetal!=null && IEContent.blockStorage!=null)
            for(int meta=0;meta<8;meta++)
                n+=pair(new ItemStack(IEContent.itemMetal,1,meta),new ItemStack(IEContent.blockStorage,1,meta));
        if(IEContent.itemMaterial!=null && IEContent.blockStoneDecoration!=null)
            n+=pair(new ItemStack(IEContent.itemMaterial,1,6),new ItemStack(IEContent.blockStoneDecoration,1,3));
        if(add(new ItemStack(Items.melon),new ItemStack(Blocks.melon_block),PACK_NINE,9))n++;
        if(add(new ItemStack(Items.glowstone_dust),new ItemStack(Blocks.glowstone),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.clay_ball),new ItemStack(Blocks.clay),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.snowball),new ItemStack(Blocks.snow),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.brick),new ItemStack(Blocks.brick_block),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.netherbrick),new ItemStack(Blocks.nether_brick),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.quartz),new ItemStack(Blocks.quartz_block),PACK_FOUR,4))n++;
        if(add(new ItemStack(Blocks.sand),new ItemStack(Blocks.sandstone),PACK_FOUR,4))n++;
        // Homogeneous 2x2 vanilla crafting patterns supported by the packing mold.
        for(int wood=0;wood<6;wood++)
            if(add(new ItemStack(Blocks.planks,1,wood),new ItemStack(Blocks.crafting_table),PACK_FOUR,4))n++;
        if(add(new ItemStack(Items.string),new ItemStack(Blocks.wool),PACK_FOUR,4))n++;
        if(add(new ItemStack(Blocks.stone),new ItemStack(Blocks.stonebrick,4,0),PACK_FOUR,4))n++;
        if(add(new ItemStack(Blocks.sandstone),new ItemStack(Blocks.sandstone,4,2),PACK_FOUR,4))n++;
        if(add(new ItemStack(Blocks.melon_block),new ItemStack(Items.melon,9,0),UNPACK,1))n++;
        return n;
    }
}
