package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Read-only preflight for the future mixer formation; this class never changes blocks. */
public final class MixerStructureCheck
{
	private MixerStructureCheck() {}
	public static boolean canForm(World world, int x, int y, int z, int facing, boolean mirrored, EntityPlayer player)
	{
		if (world == null || world.isRemote || player == null || facing < 2 || facing > 5) return false;
		ItemStack tool = player.getHeldItem();
		for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++)
		{
			int position = (h+1)*9+(l+1)*3+w+1;
			ItemStack expected = TileEntityMixer.getComponent(position);
			if (expected == null) continue;
			int[] offset = MixerLayout.offset(h, l, w, facing, mirrored);
			int xx = x+offset[0], yy = y+offset[1], zz = z+offset[2];
			if (yy < 0 || yy >= world.getActualHeight() || !world.blockExists(xx, yy, zz)
					|| world.getBlock(xx, yy, zz) != Block.getBlockFromItem(expected.getItem())
					|| world.getBlockMetadata(xx, yy, zz) != expected.getItemDamage()
					|| !player.canPlayerEdit(xx, yy, zz, facing, tool)
					|| Protection.cantBreak(player, xx, yy, zz)
					|| Protection.cantInteract(player, tool, xx, yy, zz, facing)) return false;
			TileEntity tile = world.getTileEntity(xx, yy, zz);
			if (MixerLayout.part(h, l, w) == MixerLayout.Part.PIPE)
			{
				if (!(tile instanceof TileEntityFluidPipe)) return false;
				TileEntityFluidPipe pipe = (TileEntityFluidPipe)tile;
				// Formation must not discard a covering or customised pipe data.
				if (pipe.scaffoldCovering != null || pipe.colour != 0xffffff || pipe.sideConfig == null || pipe.sideConfig.length != 6) return false;
				for (int value : pipe.sideConfig) if (value != 0) return false;
			}
			else if (tile != null) return false;
		}
		return true;
	}
}
