package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDevices;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorBelt;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Read-only preflight. Formation must separately snapshot and restore conveyor tile NBT. */
public final class AutoWorkbenchStructureCheck
{
	private AutoWorkbenchStructureCheck() {}
	public static Block componentBlock(AutoWorkbenchLayout.Part part)
	{
		switch (part)
		{
			case REDSTONE_ENGINEERING: return Blocks.redstone_block;
			case LIGHT_ENGINEERING: case HEAVY_ENGINEERING: case SCAFFOLDING: return IEContent.blockMetalDecoration;
			case TREATED_SLAB: return IEContent.blockWoodenDecoration;
			case CONVEYOR: return IEContent.blockMetalDevice;
			default: throw new IllegalArgumentException("Unknown component");
		}
	}
	public static int componentMeta(AutoWorkbenchLayout.Part part)
	{
		switch (part)
		{
			case LIGHT_ENGINEERING: return BlockMetalDecoration.META_lightEngineering;
			case HEAVY_ENGINEERING: return BlockMetalDecoration.META_heavyEngineering;
			case SCAFFOLDING: return BlockMetalDecoration.META_scaffolding;
			case TREATED_SLAB: return 2;
			case CONVEYOR: return BlockMetalDevices.META_conveyorBelt;
			case REDSTONE_ENGINEERING: return 0;
			default: throw new IllegalArgumentException("Unknown component");
		}
	}
	/** Coordinates identify the centre of the upper layer (position 13). */
	public static boolean canForm(World world, int x, int y, int z, int facing, boolean mirrored, EntityPlayer player)
	{
		if (world == null || world.isRemote || player == null || player.worldObj != world || facing < 2 || facing > 5
				|| player.getDistanceSq(x+.5,y+.5,z+.5) > 64) return false;
		ItemStack tool=player.getHeldItem();
		for (int i=0; i<18; i++)
		{
			AutoWorkbenchLayout.Part part=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
			int[] offset=AutoWorkbenchLayout.partOffset(i,facing,mirrored);
			int xx=x+offset[0], yy=y+offset[1], zz=z+offset[2];
			if (yy<0 || yy>=world.getActualHeight() || !world.blockExists(xx,yy,zz)
					|| world.getBlock(xx,yy,zz)!=componentBlock(part) || world.getBlockMetadata(xx,yy,zz)!=componentMeta(part)
					|| !player.canPlayerEdit(xx,yy,zz,facing,tool) || Protection.cantBreak(player,xx,yy,zz)
					|| Protection.cantInteract(player,tool,xx,yy,zz,facing)) return false;
			TileEntity tile=world.getTileEntity(xx,yy,zz);
			if (part==AutoWorkbenchLayout.Part.CONVEYOR)
			{
				// Customised conveyors are refused until full state-preserving formation is implemented.
				if (tile==null || tile.getClass()!=TileEntityConveyorBelt.class) return false;
				TileEntityConveyorBelt belt=(TileEntityConveyorBelt)tile;
				if (belt.transportUp || belt.transportDown || belt.dropping || belt.facing<2 || belt.facing>5) return false;
			}
			else if (tile!=null) return false;
		}
		return true;
	}
}
