package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** Technical parts are not a shortcut to forming the multiblock. */
public final class ItemBlockMultiblockPart extends ItemBlock
{
    public ItemBlockMultiblockPart(Block block){super(block);}
    @Override public void addInformation(ItemStack stack,EntityPlayer player,List lines,boolean advanced)
    {
        lines.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.multiblockPart.help"));
    }
}
