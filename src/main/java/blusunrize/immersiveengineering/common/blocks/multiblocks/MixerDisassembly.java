package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Explicit, permission-checked dismantling; not called from arbitrary block destruction. */
public final class MixerDisassembly
{
	private MixerDisassembly() {}
	private static final class Cell
	{
		int x, y, z, position;
		int[] offset;
		ItemStack original;
		NBTTagCompound tileData;
		NBTTagCompound originalTileData;
		boolean attempted;
	}
	/** Reverts all parts, or attempts rollback on failure. The caller must not also break a part. */
	public static boolean dismantle(final World world, final TileEntityMixer selected, final EntityPlayer player)
	{
		if (world == null || world.isRemote || selected == null || player == null || player.worldObj != world
				|| player.getDistanceSq(selected.xCoord+.5,selected.yCoord+.5,selected.zCoord+.5) > 64 || selected.getWorldObj() != world
				|| !world.blockExists(selected.xCoord, selected.yCoord, selected.zCoord)
				|| world.getTileEntity(selected.xCoord, selected.yCoord, selected.zCoord) != selected || !selected.formed
				|| selected.offset == null || selected.offset.length != 3 || selected.facing < 2 || selected.facing > 5
				|| Math.abs(selected.offset[0]) > 1 || Math.abs(selected.offset[1]) > 1 || Math.abs(selected.offset[2]) > 1
				|| !selected.isEmptyForDismantling()) return false;
		final int x = selected.xCoord-selected.offset[0], y = selected.yCoord-selected.offset[1], z = selected.zCoord-selected.offset[2];
		final int facing = selected.facing; final boolean mirrored = selected.mirrored;
		final Block machine = world.getBlock(selected.xCoord,selected.yCoord,selected.zCoord);
		final int metadata = world.getBlockMetadata(selected.xCoord,selected.yCoord,selected.zCoord);
		final List<Cell> cells = new ArrayList<Cell>();
		for (int h = -1; h <= 1; h++) for (int l = -1; l <= 1; l++) for (int w = -1; w <= 1; w++)
		{
			int pos = (h+1)*9+(l+1)*3+w+1; ItemStack original = TileEntityMixer.getComponent(pos);
			if (original == null) continue;
			Cell cell = new Cell(); cell.position = pos; cell.original = original;
			cell.offset = MixerLayout.offset(h,l,w,facing,mirrored);
			cell.x = x+cell.offset[0]; cell.y = y+cell.offset[1]; cell.z = z+cell.offset[2]; cells.add(cell);
		}
		return MixerFormationTransaction.run(new MixerFormationTransaction.Operations()
		{
			public int size() { return cells.size(); }
			public boolean prepare()
			{
				if (!selected.isEmptyForDismantling()) return false;
				for (Cell cell : cells)
				{
					if (!world.blockExists(cell.x,cell.y,cell.z) || world.getBlock(cell.x,cell.y,cell.z) != machine
							|| world.getBlockMetadata(cell.x,cell.y,cell.z) != metadata) return false;
					TileEntity current = world.getTileEntity(cell.x,cell.y,cell.z);
					if (!(current instanceof TileEntityMixer)) return false;
					TileEntityMixer part = (TileEntityMixer)current;
					if (!part.formed || part.pos != cell.position || part.facing != facing || part.mirrored != mirrored
							|| !Arrays.equals(part.offset, cell.offset) || !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
							|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
							|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
					cell.originalTileData = part.getOriginalTileData();
					boolean pipe = MixerLayout.part(cell.position/9-1, cell.position%9/3-1, cell.position%3-1) == MixerLayout.Part.PIPE;
					if (pipe != (cell.originalTileData != null)) return false;
					cell.tileData = new NBTTagCompound(); part.writeToNBT(cell.tileData);
				}
				return true;
			}
			public boolean replace(int i)
			{
				Cell cell = cells.get(i);
				if (player.worldObj != world || player.getDistanceSq(selected.xCoord+.5,selected.yCoord+.5,selected.zCoord+.5) > 64
						|| !world.blockExists(cell.x,cell.y,cell.z) || world.getBlock(cell.x,cell.y,cell.z) != machine
						|| world.getBlockMetadata(cell.x,cell.y,cell.z) != metadata
						|| !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
						|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
						|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
				TileEntity current = world.getTileEntity(cell.x,cell.y,cell.z);
				if (!(current instanceof TileEntityMixer)) return false;
				NBTTagCompound currentData = new NBTTagCompound(); current.writeToNBT(currentData);
				if (!cell.tileData.equals(currentData)) return false;
				cell.attempted = true;
				((TileEntityMixer)current).formed = false;
				if (!world.setBlock(cell.x,cell.y,cell.z,Block.getBlockFromItem(cell.original.getItem()),cell.original.getItemDamage(),2)) return false;
				if (cell.originalTileData != null)
				{
					TileEntity restored = world.getTileEntity(cell.x,cell.y,cell.z);
					if (!(restored instanceof TileEntityFluidPipe)) return false;
					NBTTagCompound data = (NBTTagCompound)cell.originalTileData.copy();
					data.setInteger("x", cell.x); data.setInteger("y", cell.y); data.setInteger("z", cell.z);
					restored.readFromNBT(data); restored.markDirty();
				}
				return true;
			}
			public void restore(int i)
			{
				Cell cell = cells.get(i);
				if (!cell.attempted) return;
				Block block = world.getBlock(cell.x,cell.y,cell.z);
				boolean isMachine = block == machine && world.getBlockMetadata(cell.x,cell.y,cell.z) == metadata;
				if (!isMachine && (block != Block.getBlockFromItem(cell.original.getItem()) || world.getBlockMetadata(cell.x,cell.y,cell.z) != cell.original.getItemDamage()))
					throw new IllegalStateException("Mixer rollback encountered a modified block");
				boolean previous = world.restoringBlockSnapshots; world.restoringBlockSnapshots = true;
				try
				{
					if (!isMachine && !world.setBlock(cell.x,cell.y,cell.z,machine,metadata,3)) throw new IllegalStateException("Mixer rollback failed");
					TileEntity restored = world.getTileEntity(cell.x,cell.y,cell.z);
					if (!(restored instanceof TileEntityMixer)) throw new IllegalStateException("Mixer rollback lost tile entity");
					restored.readFromNBT(cell.tileData); restored.markDirty(); world.markBlockForUpdate(cell.x,cell.y,cell.z);
				}
				finally { world.restoringBlockSnapshots = previous; }
			}
			public void finish()
			{
				for (Cell cell : cells) world.markBlockForUpdate(cell.x,cell.y,cell.z);
			}
		});
	}
}
