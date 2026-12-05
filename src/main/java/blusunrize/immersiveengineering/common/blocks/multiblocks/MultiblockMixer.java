package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Hammer-triggered mixer formation adapter. Not registered until the whole machine is ready. */
public final class MultiblockMixer implements IMultiblock
{
	private final Block formedBlock;
	public MultiblockMixer(Block formedBlock)
	{
		if (formedBlock == null) throw new IllegalArgumentException("Missing mixer block");
		this.formedBlock = formedBlock;
	}
	@Override public String getUniqueName() { return "IE:Mixer"; }
	@Override public boolean isBlockTrigger(Block block,int meta)
	{
		return block==IEContent.blockMetalDecoration && meta==BlockMetalDecoration.META_sheetMetal;
	}
	@Override public boolean createStructure(World world,int x,int y,int z,int side,EntityPlayer player)
	{
		if (world==null || world.isRemote || player==null || player.worldObj!=world || !world.blockExists(x,y,z)
				|| !isBlockTrigger(world.getBlock(x,y,z),world.getBlockMetadata(x,y,z)) || side<0 || side>5) return false;
		int facing;
		if (side<=1)
		{
			int quarter=MathHelper.floor_double(player.rotationYaw*4.0F/360.0F+0.5D)&3;
			facing=quarter==0 ? 2 : quarter==1 ? 5 : quarter==2 ? 3 : 4;
		}
		else facing=ForgeDirection.getOrientation(side).getOpposite().ordinal();
		for (boolean mirror : new boolean[]{false,true})
			for (int l=0;l<=1;l++) for (int w=0;w<=1;w++)
			{
				int[] offset=MixerLayout.offset(0,l,w,facing,mirror);
				int cx=x-offset[0], cy=y-offset[1], cz=z-offset[2];
				if (MixerFormation.form(world,cx,cy,cz,facing,mirror,player,formedBlock,0)) return true;
			}
		return false;
	}
	@Override public ItemStack[][][] getStructureManual()
	{
		ItemStack[][][] structure=new ItemStack[3][3][3];
		for(int h=0;h<3;h++) for(int l=0;l<3;l++) for(int w=0;w<3;w++)
			structure[h][l][w]=TileEntityMixer.getComponent(h*9+l*3+w);
		return structure;
	}
	@Override public ItemStack[] getTotalMaterials()
	{
		java.util.ArrayList<ItemStack> result=new java.util.ArrayList<ItemStack>();
		for(int i=0;i<27;i++)
		{
			ItemStack component=TileEntityMixer.getComponent(i); if(component==null) continue;
			ItemStack found=null;
			for(ItemStack stack:result) if(stack.isItemEqual(component)) { found=stack; break; }
			if(found==null) result.add(component.copy()); else found.stackSize++;
		}
		return result.toArray(new ItemStack[result.size()]);
	}
	@Override @SideOnly(Side.CLIENT) public boolean overwriteBlockRender(ItemStack stack,int iterator) { return false; }
	@Override public float getManualScale() { return 13; }
	@Override @SideOnly(Side.CLIENT) public boolean canRenderFormedStructure() { return false; }
	@Override @SideOnly(Side.CLIENT) public void renderFormedStructure() {}
}
