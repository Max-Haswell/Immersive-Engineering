package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** A standalone block ID avoids changing the metadata of existing machines. */
public final class BlockGardenCloche extends BlockContainer
{
	public BlockGardenCloche()
	{
		super(Material.iron);
		setBlockName(ImmersiveEngineering.MODID + ".gardenCloche");
		setBlockTextureName("immersiveengineering:garden_cloche");
		setHardness(3.0f);
		setResistance(15.0f);
		setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerBlock(this, "gardenCloche");
	}

	@Override public TileEntity createNewTileEntity(World world, int metadata) { return new TileEntityGardenCloche(); }
	@Override public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if (player.isSneaking()) return false;
		if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityGardenCloche)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_GardenCloche, world, x, y, z);
		return true;
	}
	@Override public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if (!world.isRemote && tile instanceof TileEntityGardenCloche)
		{
			TileEntityGardenCloche cloche = (TileEntityGardenCloche)tile;
			for (int i = 0; i < cloche.getSizeInventory(); i++)
			{
				ItemStack stack = cloche.getStackInSlotOnClosing(i);
				if (stack != null) world.spawnEntityInWorld(new EntityItem(world, x+.5, y+.5, z+.5, stack));
			}
		}
		super.breakBlock(world, x, y, z, oldBlock, oldMeta);
	}
}
