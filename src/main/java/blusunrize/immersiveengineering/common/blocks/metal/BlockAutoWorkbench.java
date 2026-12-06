package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchDisassembly;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/** Formed parts; normal removal is replaced with checked dismantling. */
public final class BlockAutoWorkbench extends BlockContainer
{
	public BlockAutoWorkbench()
	{
		super(Material.iron); setBlockName(ImmersiveEngineering.MODID+".autoWorkbenchPart"); setBlockTextureName("immersiveengineering:metalDeco2_sheetMetalSteel"); setHardness(3f); setResistance(15f);
	}
	@Override public TileEntity createNewTileEntity(World world,int meta) { return new TileEntityAutoWorkbench(); }
	@Override public int getRenderType() { return -1; }
	@Override public boolean isOpaqueCube() { return false; }
	@Override public boolean renderAsNormalBlock() { return false; }
	@Override public int getMobilityFlag() { return 2; }
	@Override public ArrayList<ItemStack> getDrops(World world,int x,int y,int z,int meta,int fortune) { return new ArrayList<ItemStack>(); }
	@Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean willHarvest)
	{
		TileEntity tile=world.getTileEntity(x,y,z);
		if(tile instanceof TileEntityAutoWorkbench && ((TileEntityAutoWorkbench)tile).formed) return false;
		return super.removedByPlayer(world,player,x,y,z,willHarvest);
	}
	@Override public void onBlockExploded(World world,int x,int y,int z,Explosion explosion)
	{
		TileEntity tile=world.getTileEntity(x,y,z);
		if(!(tile instanceof TileEntityAutoWorkbench) || !((TileEntityAutoWorkbench)tile).formed) super.onBlockExploded(world,x,y,z,explosion);
	}
	@Override public boolean onBlockActivated(World world,int x,int y,int z,EntityPlayer player,int side,float hx,float hy,float hz)
	{
		TileEntity current=world.getTileEntity(x,y,z);
		if(!(current instanceof TileEntityAutoWorkbench) || player==null) return false;
		TileEntityAutoWorkbench selected=(TileEntityAutoWorkbench)current;
		if(!selected.formed)
		{
			if(!world.isRemote) player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("desc.ImmersiveEngineering.multiblockPart.unformed"));
			return true;
		}
		if(player.isSneaking())
		{
			if(!Utils.isHammer(player.getHeldItem())) return false;
			if(!world.isRemote) AutoWorkbenchDisassembly.dismantle(world,selected,player);
			return true;
		}
		TileEntityAutoWorkbench master=selected.pos==TileEntityAutoWorkbench.MASTER ? selected : selected.master();
		if(master==null || !selected.canAccessContainer(player)) return false;
		if(!world.isRemote) player.openGui(ImmersiveEngineering.instance,Lib.GUIID_AutoWorkbench,world,master.xCoord,master.yCoord,master.zCoord);
		return true;
	}
}
