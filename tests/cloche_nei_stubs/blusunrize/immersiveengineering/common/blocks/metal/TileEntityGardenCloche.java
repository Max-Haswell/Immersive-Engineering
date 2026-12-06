package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
public class TileEntityGardenCloche {
 public static ItemStack[] builtinHarvest(ItemStack seed,ItemStack soil){return seed.getItem()==Items.wheat_seeds && soil.getItem()==Blocks.dirt ? new ItemStack[]{new ItemStack(Items.wheat),new ItemStack(Items.wheat_seeds)} : null;}
}
