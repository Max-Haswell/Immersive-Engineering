package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.Arrays;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorBelt;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Prepared all-parts dismantling transaction. Not connected to player actions yet. */
public final class AutoWorkbenchDisassembly
{
	private AutoWorkbenchDisassembly() {}
	private static final class Cell
	{
		int x,y,z,position,metadata; int[] offset; Block original; NBTTagCompound data,originalData; boolean attempted;
	}
	public static boolean dismantle(final World world,final TileEntityAutoWorkbench selected,final EntityPlayer player)
	{
		if(world==null || world.isRemote || selected==null || player==null || player.worldObj!=world || selected.getWorldObj()!=world
				|| player.getDistanceSq(selected.xCoord+.5,selected.yCoord+.5,selected.zCoord+.5)>64
				|| !world.blockExists(selected.xCoord,selected.yCoord,selected.zCoord)
				|| world.getTileEntity(selected.xCoord,selected.yCoord,selected.zCoord)!=selected || !selected.formed
				|| selected.facing<2 || selected.facing>5 || selected.pos<0 || selected.pos>=18
				|| !Arrays.equals(selected.offset,AutoWorkbenchLayout.partOffset(selected.pos,selected.facing,selected.mirrored))
				|| !selected.isEmptyForDismantling()) return false;
		final int x=selected.xCoord-selected.offset[0], y=selected.yCoord-selected.offset[1], z=selected.zCoord-selected.offset[2];
		final int facing=selected.facing; final boolean mirrored=selected.mirrored;
		final Block machine=world.getBlock(selected.xCoord,selected.yCoord,selected.zCoord);
		final int machineMeta=world.getBlockMetadata(selected.xCoord,selected.yCoord,selected.zCoord);
		final Cell[] cells=new Cell[18];
		for(int i=0;i<cells.length;i++)
		{
			Cell cell=new Cell(); cell.position=i; cell.offset=AutoWorkbenchLayout.partOffset(i,facing,mirrored);
			cell.x=x+cell.offset[0]; cell.y=y+cell.offset[1]; cell.z=z+cell.offset[2];
			AutoWorkbenchLayout.Part part=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
			cell.original=AutoWorkbenchStructureCheck.componentBlock(part); cell.metadata=AutoWorkbenchStructureCheck.componentMeta(part); cells[i]=cell;
		}
		return MixerFormationTransaction.run(new MixerFormationTransaction.Operations()
		{
			public int size() { return cells.length; }
			public boolean prepare()
			{
				if(!selected.isEmptyForDismantling()) return false;
				for(Cell cell:cells)
				{
					if(!world.blockExists(cell.x,cell.y,cell.z) || world.getBlock(cell.x,cell.y,cell.z)!=machine
							|| world.getBlockMetadata(cell.x,cell.y,cell.z)!=machineMeta) return false;
					TileEntity current=world.getTileEntity(cell.x,cell.y,cell.z);
					if(!(current instanceof TileEntityAutoWorkbench)) return false;
					TileEntityAutoWorkbench part=(TileEntityAutoWorkbench)current;
					if(!part.formed || part.pos!=cell.position || part.facing!=facing || part.mirrored!=mirrored
							|| !Arrays.equals(part.offset,cell.offset) || !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
							|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
							|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
					cell.originalData=part.getOriginalTileData();
					boolean conveyor=AutoWorkbenchLayout.part(cell.position/9-1,cell.position%9/3,cell.position%3-1)==AutoWorkbenchLayout.Part.CONVEYOR;
					if(conveyor!=(cell.originalData!=null)) return false;
					cell.data=new NBTTagCompound(); part.writeToNBT(cell.data);
				}
				return true;
			}
			public boolean replace(int i)
			{
				Cell cell=cells[i];
				if(player.worldObj!=world || player.getDistanceSq(selected.xCoord+.5,selected.yCoord+.5,selected.zCoord+.5)>64
						|| !world.blockExists(cell.x,cell.y,cell.z) || world.getBlock(cell.x,cell.y,cell.z)!=machine
						|| world.getBlockMetadata(cell.x,cell.y,cell.z)!=machineMeta
						|| !player.canPlayerEdit(cell.x,cell.y,cell.z,facing,player.getHeldItem())
						|| Protection.cantBreak(player,cell.x,cell.y,cell.z)
						|| Protection.cantInteract(player,player.getHeldItem(),cell.x,cell.y,cell.z,facing)) return false;
				TileEntity current=world.getTileEntity(cell.x,cell.y,cell.z);
				if(!(current instanceof TileEntityAutoWorkbench)) return false;
				NBTTagCompound data=new NBTTagCompound(); current.writeToNBT(data); if(!cell.data.equals(data)) return false;
				cell.attempted=true; ((TileEntityAutoWorkbench)current).formed=false;
				if(!world.setBlock(cell.x,cell.y,cell.z,cell.original,cell.metadata,2)) return false;
				if(cell.originalData!=null)
				{
					TileEntity restored=world.getTileEntity(cell.x,cell.y,cell.z);
					if(restored==null || restored.getClass()!=TileEntityConveyorBelt.class) return false;
					NBTTagCompound original=(NBTTagCompound)cell.originalData.copy();
					original.setInteger("x",cell.x); original.setInteger("y",cell.y); original.setInteger("z",cell.z);
					restored.readFromNBT(original); restored.markDirty();
				}
				return true;
			}
			public void restore(int i)
			{
				Cell cell=cells[i]; if(!cell.attempted) return;
				Block block=world.getBlock(cell.x,cell.y,cell.z);
				boolean isMachine=block==machine && world.getBlockMetadata(cell.x,cell.y,cell.z)==machineMeta;
				if(!isMachine && (block!=cell.original || world.getBlockMetadata(cell.x,cell.y,cell.z)!=cell.metadata))
					throw new IllegalStateException("Auto workbench rollback encountered a modified block");
				boolean old=world.restoringBlockSnapshots; world.restoringBlockSnapshots=true;
				try
				{
					if(!isMachine && !world.setBlock(cell.x,cell.y,cell.z,machine,machineMeta,3)) throw new IllegalStateException("Auto workbench rollback failed");
					TileEntity restored=world.getTileEntity(cell.x,cell.y,cell.z);
					if(!(restored instanceof TileEntityAutoWorkbench)) throw new IllegalStateException("Auto workbench rollback lost tile entity");
					restored.readFromNBT(cell.data); restored.markDirty(); world.markBlockForUpdate(cell.x,cell.y,cell.z);
				}
				finally { world.restoringBlockSnapshots=old; }
			}
			public void finish() { for(Cell cell:cells) world.markBlockForUpdate(cell.x,cell.y,cell.z); }
		});
	}
}
