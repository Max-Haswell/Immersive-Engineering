package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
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
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpSpace"));
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpDirection"));
		lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.teslaPrototype.helpDismantle"));
	}
    @Override public boolean placeBlockAt(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,int side,float hx,float hy,float hz,int meta)
    {return TwoBlockTeslaItemPlacement.place(world,player,stack,field_150939_a,x,y,z,side);}
}
