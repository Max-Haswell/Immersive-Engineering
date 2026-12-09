package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Lib;
import com.gamerforea.immersiveengineering.Protection;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** Metadata 0 is the old one-block cloche; new structures use 3/1/2. */
public final class BlockGardenCloche extends BlockContainer
{
	public static final int LEGACY = 0, BASE = 3;
	@SideOnly(Side.CLIENT) private IIcon invisible;
	public BlockGardenCloche()
	{
		super(Material.iron);
		setBlockName(ImmersiveEngineering.MODID + ".gardenCloche");
		setBlockTextureName("immersiveengineering:garden_cloche");
		setHardness(3.0f);
		setResistance(15.0f);
		setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerBlock(this, ItemBlockGardenCloche.class, "gardenCloche");
	}
	@Override public int getRenderType() { return 0; }
	@Override public boolean isOpaqueCube() { return false; }
	@Override public boolean renderAsNormalBlock() { return false; }
	@Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister icons)
	{
		super.registerBlockIcons(icons);
		invisible = icons.registerIcon("immersiveengineering:garden_cloche_blank");
	}
	@Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return meta == LEGACY ? blockIcon : invisible; }
	@Override public int damageDropped(int metadata) { return 0; }
	@Override public TileEntity createNewTileEntity(World world, int metadata) { return new TileEntityGardenCloche(); }

	private int baseY(int y, int meta) { return y - GardenClocheLogic.partOffset(meta); }
	private boolean isPart(World world, int x, int y, int z, int part)
	{
		return world.blockExists(x, y, z) && world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) == (part == 0 ? BASE : part);
	}
	@Override public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if (player == null) return false;
		int meta = world.getBlockMetadata(x, y, z), masterY = baseY(y, meta);
		if (player.isSneaking())
		{
			ItemStack held=player.getHeldItem();
			if (held==null || !(held.getItem() instanceof net.minecraftforge.fluids.IFluidContainerItem)) return false;
			if ((meta == 1 || meta == 2) && !isPart(world,x,masterY,z,0)) return false;
			if (!world.isRemote && world.getTileEntity(x,masterY,z) instanceof TileEntityGardenCloche)
				((TileEntityGardenCloche)world.getTileEntity(x,masterY,z)).transferHeldDynamicFluid(player,y,side,false);
			return true;
		}
		if (TileEntityGardenCloche.isManualWaterContainer(player.getHeldItem()))
		{
			if ((meta == 1 || meta == 2) && !isPart(world, x, masterY, z, 0)) return false;
			if (!world.isRemote && world.getTileEntity(x, masterY, z) instanceof TileEntityGardenCloche)
				((TileEntityGardenCloche)world.getTileEntity(x, masterY, z)).fillHeldWater(player,y,side);
			return true;
		}
		if (TileEntityGardenCloche.isManualEmptyWaterContainer(player.getHeldItem())
				|| GardenClocheManualNutrient.recognizesEmpty(player.getHeldItem()))
		{
			if ((meta == 1 || meta == 2) && !isPart(world, x, masterY, z, 0)) return false;
			if (!world.isRemote && world.getTileEntity(x, masterY, z) instanceof TileEntityGardenCloche)
				((TileEntityGardenCloche)world.getTileEntity(x, masterY, z)).drainHeldContainer(player,y,side);
			return true;
		}
		if (GardenClocheManualNutrient.resolve(player.getHeldItem()) != null)
		{
			if ((meta == 1 || meta == 2) && !isPart(world, x, masterY, z, 0)) return false;
			if (!world.isRemote && world.getTileEntity(x, masterY, z) instanceof TileEntityGardenCloche)
				((TileEntityGardenCloche)world.getTileEntity(x, masterY, z)).fillHeldNutrient(player,y,side);
			return true;
		}
		ItemStack held=player.getHeldItem();
		if (held!=null && held.getItem() instanceof net.minecraftforge.fluids.IFluidContainerItem)
		{
			if ((meta == 1 || meta == 2) && !isPart(world,x,masterY,z,0)) return false;
			if (!world.isRemote && world.getTileEntity(x,masterY,z) instanceof TileEntityGardenCloche)
				((TileEntityGardenCloche)world.getTileEntity(x,masterY,z)).transferHeldDynamicFluid(player,y,side,true);
			return true;
		}
		if ((meta == 1 || meta == 2) && !isPart(world, x, masterY, z, 0)) return false;
		if (!world.isRemote && meta != LEGACY && y != masterY && Protection.cantInteract(player, player.getHeldItem(), x, masterY, z, side)) return false;
		if (!world.isRemote && world.getTileEntity(x, masterY, z) instanceof TileEntityGardenCloche)
		{
			TileEntityGardenCloche cloche = (TileEntityGardenCloche)world.getTileEntity(x, masterY, z);
			if (!cloche.canAccessContainer(player) || Protection.cantInteract(player, player.getHeldItem(), x, y, z, side)) return false;
			// Old full cloches have no saved owner; claim only after a permitted interaction.
			if (cloche.isFullCloche() && !cloche.hasOwner() && player.canPlayerEdit(x, masterY, z, side, player.getHeldItem())
					&& !Protection.cantInteract(player, player.getHeldItem(), x, masterY, z, side)) cloche.setOwner(player);
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_GardenCloche, world, x, masterY, z);
		}
		return true;
	}
	@Override public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		int meta = world.getBlockMetadata(x, y, z), masterY = baseY(y, meta);
		if (!world.isRemote && meta != LEGACY && isPart(world, x, masterY, z, 0))
			for (int part = 0; part < 3; part++)
			{
				int py = masterY + part;
				if (py != y && isPart(world, x, py, z, part) && Protection.cantBreak(player, x, py, z)) return false;
			}
		return super.removedByPlayer(world, player, x, y, z, willHarvest);
	}
	@Override public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		TileEntityGardenCloche cloche = tile instanceof TileEntityGardenCloche ? (TileEntityGardenCloche)tile : null;
		if (!world.isRemote && !world.restoringBlockSnapshots && cloche != null)
		{
			if ((oldMeta == LEGACY || oldMeta == BASE) && world.getGameRules().getGameRuleBooleanValue("doTileDrops"))
				for (int i = 0; i < cloche.getSizeInventory(); i++)
				{
					ItemStack stack = cloche.getStackInSlotOnClosing(i);
					if (stack != null) world.spawnEntityInWorld(new EntityItem(world, x+.5, y+.5, z+.5, stack));
				}
			if (oldMeta != LEGACY && !cloche.dismantling)
			{
				int masterY = baseY(y, oldMeta);
				// Only touch linked parts of this structure, never neighboring legacy machines.
				if (oldMeta == BASE || isPart(world, x, masterY, z, 0))
				{
					cloche.dismantling = true;
					for (int part = 0; part < 3; part++)
						if (masterY+part != y && isPart(world, x, masterY+part, z, part))
						{
							TileEntity other = world.getTileEntity(x, masterY+part, z);
							if (other instanceof TileEntityGardenCloche) ((TileEntityGardenCloche)other).dismantling = true;
						}
					for (int part = 0; part < 3; part++)
						if (masterY+part != y && isPart(world, x, masterY+part, z, part)) world.setBlockToAir(x, masterY+part, z);
				}
			}
		}
		super.breakBlock(world, x, y, z, oldBlock, oldMeta);
	}
}
