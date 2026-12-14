package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public final class ItemBlockGunTurretPrototype extends ItemBlock
{
    public ItemBlockGunTurretPrototype(Block block){super(block);}
    @Override public void addInformation(ItemStack stack,EntityPlayer player,java.util.List lines,boolean advanced)
    {
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.help"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpAmmo"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpPower"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpRange"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpRedstone"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpSpace"));
        lines.add(net.minecraft.util.StatCollector.translateToLocal("desc.ImmersiveEngineering.gunTurretPrototype.helpDismantle"));
    }
    @Override public boolean placeBlockAt(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,int side,float hx,float hy,float hz,int meta)
    {return TwoBlockTurretItemPlacement.place(world,player,stack,field_150939_a,x,y,z,side);}
}
