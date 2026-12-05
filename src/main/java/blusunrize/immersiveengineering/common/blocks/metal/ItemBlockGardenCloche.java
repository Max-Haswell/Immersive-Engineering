package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.Block;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Place all three pieces in the normal Forge snapshot / multi-place transaction. */
public final class ItemBlockGardenCloche extends ItemBlock
{
	public ItemBlockGardenCloche(Block block) { super(block); }

	@Override public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
			int side, float hitX, float hitY, float hitZ, int metadata)
	{
		if (y < 0 || y + 2 >= world.getActualHeight()) return false;
		for (int part = 1; part <= 2; part++)
		{
			int py = y + part;
			// Never replace vegetation, machines, or blocks in unloaded chunks.
			if (!world.blockExists(x, py, z) || !world.isAirBlock(x, py, z)
					|| !player.canPlayerEdit(x, py, z, side, stack)
					|| (!world.isRemote && (Protection.cantBreak(player, x, py, z) || Protection.cantInteract(player, stack, x, py, z, side)))
					|| !world.checkNoEntityCollision(AxisAlignedBB.getBoundingBox(x, py, z, x+1, py+1, z+1))) return false;
		}
		if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, BlockGardenCloche.BASE)) return false;
		for (int part = 1; part <= 2; part++)
			if (!world.setBlock(x, y + part, z, field_150939_a, part, 3))
			{
				boolean previous = world.restoringBlockSnapshots;
				world.restoringBlockSnapshots = true;
				try
				{
					for (int i = part - 1; i >= 0; i--)
						if (world.getBlock(x, y+i, z) == field_150939_a) world.setBlockToAir(x, y+i, z);
				}
				finally { world.restoringBlockSnapshots = previous; }
				return false;
			}
		if (!world.isRemote)
		{
			TileEntity tile = world.getTileEntity(x, y, z);
			if (tile instanceof TileEntityGardenCloche)
			{
				TileEntityGardenCloche cloche = (TileEntityGardenCloche)tile;
				int direction = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
				cloche.setFacing(direction == 0 ? 2 : direction == 1 ? 5 : direction == 2 ? 3 : 4);
				cloche.setOwner(player);
				world.markBlockForUpdate(x, y, z);
			}
		}
		return true;
	}
}
