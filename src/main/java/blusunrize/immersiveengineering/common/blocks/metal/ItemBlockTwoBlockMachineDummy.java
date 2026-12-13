package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** No manual item placement until paired placement and teardown are complete. */
public final class ItemBlockTwoBlockMachineDummy extends ItemBlock
{
    public ItemBlockTwoBlockMachineDummy(Block block){super(block);}
    @Override public boolean onItemUse(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,int side,float hx,float hy,float hz){return false;}
    @Override public boolean placeBlockAt(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,int side,float hx,float hy,float hz,int meta){return false;}
}
