package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Soil rules shared by selection, growth, rendering and the recipe viewer. */
public final class GardenClocheSoil
{
    private GardenClocheSoil() {}
    private static boolean block(ItemStack stack, net.minecraft.block.Block block, int meta)
    {
        return stack!=null && stack.stackSize>0 && stack.getItem()==Item.getItemFromBlock(block) && stack.getItemDamage()==meta;
    }
    public static boolean dirt(ItemStack stack) { return block(stack,Blocks.dirt,0); }
    public static boolean mushrooms(ItemStack stack) { return block(stack,Blocks.mycelium,0) || block(stack,Blocks.dirt,2); }
    public static boolean soulSand(ItemStack stack) { return block(stack,Blocks.soul_sand,0); }
    public static boolean sand(ItemStack stack)
    {
        if(stack==null || stack.getItem()==null || stack.stackSize<=0) return false;
        if(block(stack,Blocks.sand,0) || block(stack,Blocks.sand,1)) return true;
        for(int id:OreDictionary.getOreIDs(stack)) if("sand".equals(OreDictionary.getOreName(id))) return true;
        return false;
    }
    public static boolean builtin(ItemStack stack)
    { return dirt(stack) || mushrooms(stack) || soulSand(stack) || sand(stack); }
}
