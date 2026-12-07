package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
public class TileEntityGardenCloche {
 public static Object extraSand; public static ItemStack testFertilizer;
 public static float fertilizerMultiplier(ItemStack stack){return stack!=null && stack.stackSize>0 && testFertilizer!=null && stack.getItem()==testFertilizer.getItem() && stack.getItemDamage()==testFertilizer.getItemDamage() && ItemStack.areItemStackTagsEqual(stack,testFertilizer) ? 1.5f : 0f;}
 public static ItemStack[] builtinHarvest(ItemStack seed,ItemStack soil){if(seed.getItem()==Items.reeds && soil.getItem()==extraSand) return new ItemStack[]{new ItemStack(Items.reeds,2,0)};return seed.getItem()==Items.wheat_seeds && soil.getItem()==Blocks.dirt ? new ItemStack[]{new ItemStack(Items.wheat),new ItemStack(Items.wheat_seeds)} : null;}
}
