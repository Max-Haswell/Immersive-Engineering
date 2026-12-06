package blusunrize.immersiveengineering.common.blocks.metal;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Prototype placement adapter; only a permitted real player can establish ownership. */
public final class ItemBlockTeslaCoil extends ItemBlock
{
	public ItemBlockTeslaCoil(Block block) { super(block); }
	@Override public void addInformation(ItemStack stack, EntityPlayer player, java.util.List lines, boolean advanced)
	{
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpPulse"));
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpHostile"));
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpRecovery"));
	}
	@Override public boolean placeBlockAt(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,
			int side,float hitX,float hitY,float hitZ,int metadata)
	{
		if(stack==null || stack.stackSize<=0 || player==null || world==null || player.worldObj!=world
				|| y<0 || y>=world.getActualHeight() || !world.blockExists(x,y,z)
				|| player.getDistanceSq(x+.5,y+.5,z+.5)>64 || !player.canPlayerEdit(x,y,z,side,stack)
				|| (!world.isRemote && (Protection.cantBreak(player,x,y,z) || Protection.cantInteract(player,stack,x,y,z,side)))) return false;
		if(!super.placeBlockAt(stack,player,world,x,y,z,side,hitX,hitY,hitZ,metadata)) return false;
		if(!world.isRemote)
		{
			TileEntity tile=world.getTileEntity(x,y,z);
			if(tile instanceof TileEntityTeslaCoil) { ((TileEntityTeslaCoil)tile).setOwner(player); tile.markDirty(); }
		}
		return true;
	}
}
