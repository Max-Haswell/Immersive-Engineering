package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Prepared formation transaction; intentionally not wired to a registered block yet. */
public final class AutoWorkbenchFormation
{
	private AutoWorkbenchFormation() {}
	private static final class Cell
	{
		int x,y,z,position,metadata; int[] offset; Block block; NBTTagCompound tileData; boolean attempted;
	}
	public static boolean form(final World world,final int x,final int y,final int z,final int facing,
			final boolean mirrored,final EntityPlayer player,final Block formedBlock,final int formedMeta)
	{
		if (world==null || world.isRemote || player==null || player.worldObj!=world || player.getDistanceSq(x+.5,y+.5,z+.5)>64
				|| facing<2 || facing>5 || formedBlock==null || formedMeta<0 || formedMeta>15) return false;
		final Cell[] cells=new Cell[18];
		for(int i=0;i<cells.length;i++)
		{
			Cell cell=new Cell(); cell.position=i; cell.offset=AutoWorkbenchLayout.partOffset(i,facing,mirrored);
			cell.x=x+cell.offset[0]; cell.y=y+cell.offset[1]; cell.z=z+cell.offset[2]; cells[i]=cell;
		}
		return MixerFormationTransaction.run(new MixerFormationTransaction.Operations()
		{
			public int size() { return cells.length; }
			public boolean prepare()
			{
				if (!AutoWorkbenchStructureCheck.canForm(world,x,y,z,facing,mirrored,player)) return false;
				for(Cell cell:cells)
				{
					cell.block=world.getBlock(cell.x,cell.y,cell.z); cell.metadata=world.getBlockMetadata(cell.x,cell.y,cell.z);
					if(cell.block==formedBlock && cell.metadata==formedMeta) return false;
					TileEntity previous=world.getTileEntity(cell.x,cell.y,cell.z);
					if(previous!=null) { cell.tileData=new NBTTagCompound(); previous.writeToNBT(cell.tileData); }
				}
				return true;
			}
			public boolean replace(int index)
			{
				Cell cell=cells[index];
				if(player.worldObj!=world || player.getDistanceSq(x+.5,y+.5,z+.5)>64 || !world.blockExists(cell.x,cell.y,cell.z)
						|| world.getBlock(cell.x,cell.y,cell.z)!=cell.block || world.getBlockMetadata(cell.x,cell.y,cell.z)!=cell.metadata
						|| !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
						|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
						|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
				TileEntity previous=world.getTileEntity(cell.x,cell.y,cell.z);
				if(cell.tileData==null ? previous!=null : previous==null) return false;
				if(previous!=null)
				{
					NBTTagCompound current=new NBTTagCompound(); previous.writeToNBT(current);
					if(!cell.tileData.equals(current)) return false;
				}
				cell.attempted=true;
				if(!world.setBlock(cell.x,cell.y,cell.z,formedBlock,formedMeta,2)) return false;
				TileEntity current=world.getTileEntity(cell.x,cell.y,cell.z);
				if(!(current instanceof TileEntityAutoWorkbench)) return false;
				TileEntityAutoWorkbench part=(TileEntityAutoWorkbench)current;
				part.pos=cell.position; part.offset=cell.offset.clone(); part.facing=facing; part.mirrored=mirrored;
				part.setOriginalTileData(cell.tileData);
				if(cell.position==TileEntityAutoWorkbench.MASTER) part.setOwner(player);
				return true;
			}
			public void restore(int index)
			{
				Cell cell=cells[index]; if(!cell.attempted) return;
				if(world.getBlock(cell.x,cell.y,cell.z)!=formedBlock || world.getBlockMetadata(cell.x,cell.y,cell.z)!=formedMeta) return;
				TileEntity before=world.getTileEntity(cell.x,cell.y,cell.z);
				if(before instanceof TileEntityAutoWorkbench) ((TileEntityAutoWorkbench)before).formed=false;
				boolean old=world.restoringBlockSnapshots; world.restoringBlockSnapshots=true;
				try
				{
					if(!world.setBlock(cell.x,cell.y,cell.z,cell.block,cell.metadata,3)) throw new IllegalStateException("Auto workbench rollback failed");
					TileEntity restored=world.getTileEntity(cell.x,cell.y,cell.z);
					if(cell.tileData!=null)
					{
						if(restored==null) throw new IllegalStateException("Auto workbench rollback lost tile entity");
						restored.readFromNBT(cell.tileData); restored.markDirty();
					}
				}
				finally { world.restoringBlockSnapshots=old; }
			}
			public void finish()
			{
				for(Cell cell:cells)
				{
					TileEntity current=world.getTileEntity(cell.x,cell.y,cell.z);
					if(world.getBlock(cell.x,cell.y,cell.z)!=formedBlock || world.getBlockMetadata(cell.x,cell.y,cell.z)!=formedMeta
							|| !(current instanceof TileEntityAutoWorkbench) || ((TileEntityAutoWorkbench)current).pos!=cell.position)
						throw new IllegalStateException("Auto workbench part disappeared during formation");
				}
				for(Cell cell:cells)
				{
					TileEntityAutoWorkbench part=(TileEntityAutoWorkbench)world.getTileEntity(cell.x,cell.y,cell.z);
					part.formed=true; part.markDirty(); world.markBlockForUpdate(cell.x,cell.y,cell.z);
				}
			}
		});
	}
}
