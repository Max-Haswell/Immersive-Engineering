package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Formation transaction. Not registered as a multiblock until safe dismantling is implemented. */
public final class MixerFormation
{
	private MixerFormation() {}
	private static final class Cell
	{
		int x, y, z, position;
		int[] offset;
		Block block;
		int metadata;
		NBTTagCompound tileData;
		boolean attempted;
	}
	public static boolean form(final World world, final int x, final int y, final int z, final int facing,
			final boolean mirrored, final EntityPlayer player, final Block formedBlock, final int formedMeta)
	{
		if (world == null || world.isRemote || player == null || player.worldObj != world
				|| player.getDistanceSq(x+.5,y+.5,z+.5) > 64 || facing < 2 || facing > 5
				|| formedBlock == null || formedMeta < 0 || formedMeta > 15) return false;
		final List<Cell> cells = new ArrayList<Cell>();
		for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++)
		{
			int position = (h+1)*9+(l+1)*3+w+1;
			if (TileEntityMixer.getComponent(position) == null) continue;
			Cell cell = new Cell(); cell.position = position; cell.offset = MixerLayout.offset(h,l,w,facing,mirrored);
			cell.x = x+cell.offset[0]; cell.y = y+cell.offset[1]; cell.z = z+cell.offset[2]; cells.add(cell);
		}
		return MixerFormationTransaction.run(new MixerFormationTransaction.Operations()
		{
			public int size() { return cells.size(); }
			public boolean prepare()
			{
				if (!MixerStructureCheck.canForm(world, x, y, z, facing, mirrored, player)) return false;
				for (Cell cell : cells)
				{
					cell.block = world.getBlock(cell.x, cell.y, cell.z);
					cell.metadata = world.getBlockMetadata(cell.x, cell.y, cell.z);
					if (cell.block == formedBlock && cell.metadata == formedMeta) return false;
					TileEntity tile = world.getTileEntity(cell.x, cell.y, cell.z);
					if (tile != null) { cell.tileData = new NBTTagCompound(); tile.writeToNBT(cell.tileData); }
				}
				return true;
			}
			public boolean replace(int index)
			{
				Cell cell = cells.get(index);
				if (player.worldObj != world || player.getDistanceSq(x+.5,y+.5,z+.5) > 64
						|| !world.blockExists(cell.x,cell.y,cell.z) || world.getBlock(cell.x,cell.y,cell.z) != cell.block
						|| world.getBlockMetadata(cell.x,cell.y,cell.z) != cell.metadata
						|| !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
						|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
						|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
				TileEntity previousTile = world.getTileEntity(cell.x,cell.y,cell.z);
				if (cell.tileData == null ? previousTile != null : previousTile == null) return false;
				if (previousTile != null)
				{
					NBTTagCompound currentData = new NBTTagCompound(); previousTile.writeToNBT(currentData);
					if (!cell.tileData.equals(currentData)) return false;
				}
				cell.attempted = true;
				if (!world.setBlock(cell.x, cell.y, cell.z, formedBlock, formedMeta, 2)) return false;
				TileEntity current = world.getTileEntity(cell.x, cell.y, cell.z);
				if (!(current instanceof TileEntityMixer)) return false;
				TileEntityMixer tile = (TileEntityMixer)current;
				tile.pos = cell.position; tile.offset = cell.offset.clone(); tile.facing = facing; tile.mirrored = mirrored;
				tile.setOriginalTileData(cell.tileData);
				if (cell.position == TileEntityMixer.MASTER) tile.setOwner(player);
				return true;
			}
			public void restore(int index)
			{
				Cell cell = cells.get(index);
				if (!cell.attempted) return;
				if (world.getBlock(cell.x, cell.y, cell.z) != formedBlock || world.getBlockMetadata(cell.x,cell.y,cell.z) != formedMeta) return;
				TileEntity before = world.getTileEntity(cell.x,cell.y,cell.z);
				if (before instanceof TileEntityMixer) ((TileEntityMixer)before).formed = false;
				boolean previous = world.restoringBlockSnapshots; world.restoringBlockSnapshots = true;
				try
				{
					if (!world.setBlock(cell.x, cell.y, cell.z, cell.block, cell.metadata, 3)) throw new IllegalStateException("Mixer rollback failed");
					TileEntity restored = world.getTileEntity(cell.x, cell.y, cell.z);
					if (cell.tileData != null)
					{
						if (restored == null) throw new IllegalStateException("Mixer rollback lost tile entity");
						restored.readFromNBT(cell.tileData); restored.markDirty();
					}
				}
				finally { world.restoringBlockSnapshots = previous; }
			}
			public void finish()
			{
				for (Cell cell : cells)
				{
					TileEntity current = world.getTileEntity(cell.x,cell.y,cell.z);
					if (world.getBlock(cell.x,cell.y,cell.z) != formedBlock || world.getBlockMetadata(cell.x,cell.y,cell.z) != formedMeta
							|| !(current instanceof TileEntityMixer) || ((TileEntityMixer)current).pos != cell.position)
						throw new IllegalStateException("Mixer part disappeared during formation");
				}
				for (Cell cell : cells)
				{
					TileEntityMixer tile = (TileEntityMixer)world.getTileEntity(cell.x,cell.y,cell.z);
					tile.formed = true; tile.markDirty(); world.markBlockForUpdate(cell.x, cell.y, cell.z);
				}
			}
		});
	}
}
