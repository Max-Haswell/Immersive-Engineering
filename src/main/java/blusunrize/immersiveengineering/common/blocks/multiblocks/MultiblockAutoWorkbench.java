package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Prepared hammer adapter; tries both treated slabs and both mirror configurations. */
public final class MultiblockAutoWorkbench implements IMultiblock
{
	private final Block formedBlock;
	public MultiblockAutoWorkbench(Block block)
	{
		if(block==null) throw new IllegalArgumentException("Missing auto workbench block"); formedBlock=block;
	}
	@Override public String getUniqueName() { return "IE:AutoWorkbench"; }
	@Override public boolean isBlockTrigger(Block block,int meta)
	{
		return block==AutoWorkbenchStructureCheck.componentBlock(AutoWorkbenchLayout.Part.TREATED_SLAB)
				&& meta==AutoWorkbenchStructureCheck.componentMeta(AutoWorkbenchLayout.Part.TREATED_SLAB);
	}
	@Override public boolean createStructure(World world,int x,int y,int z,int side,EntityPlayer player)
	{
		if(world==null || world.isRemote || player==null || player.worldObj!=world || side<0 || side>5
				|| !world.blockExists(x,y,z) || !isBlockTrigger(world.getBlock(x,y,z),world.getBlockMetadata(x,y,z))) return false;
		int facing;
		if(side<=1)
		{
			int quarter=MathHelper.floor_double(player.rotationYaw*4.0F/360.0F+0.5D)&3;
			facing=quarter==0 ? 2 : quarter==1 ? 5 : quarter==2 ? 3 : 4;
		}
		else facing=ForgeDirection.getOrientation(side).getOpposite().ordinal();
		for(boolean mirror:new boolean[]{false,true}) for(int pos:new int[]{10,11})
		{
			int[] offset=AutoWorkbenchLayout.partOffset(pos,facing,mirror);
			if(AutoWorkbenchFormation.form(world,x-offset[0],y-offset[1],z-offset[2],facing,mirror,player,formedBlock,0)) return true;
		}
		return false;
	}
	@Override public ItemStack[][][] getStructureManual()
	{
		ItemStack[][][] result=new ItemStack[2][3][3];
		for(int i=0;i<18;i++)
		{
			AutoWorkbenchLayout.Part part=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
			result[i/9][i%9/3][i%3]=new ItemStack(AutoWorkbenchStructureCheck.componentBlock(part),1,AutoWorkbenchStructureCheck.componentMeta(part));
		}
		return result;
	}
	@Override public ItemStack[] getTotalMaterials()
	{
		java.util.ArrayList<ItemStack> result=new java.util.ArrayList<ItemStack>();
		for(ItemStack[][] layer:getStructureManual()) for(ItemStack[] row:layer) for(ItemStack component:row)
		{
			ItemStack found=null;
			for(ItemStack stack:result) if(stack.isItemEqual(component)) { found=stack; break; }
			if(found==null) result.add(component.copy()); else found.stackSize++;
		}
		return result.toArray(new ItemStack[result.size()]);
	}
	@Override @SideOnly(Side.CLIENT) public boolean overwriteBlockRender(ItemStack stack,int iterator) { return false; }
	@Override public float getManualScale() { return 15; }
	@Override @SideOnly(Side.CLIENT) public boolean canRenderFormedStructure() { return false; }
	@Override @SideOnly(Side.CLIENT) public void renderFormedStructure() {}
}
