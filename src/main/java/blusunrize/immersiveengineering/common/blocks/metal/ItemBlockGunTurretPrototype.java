package blusunrize.immersiveengineering.common.blocks.metal;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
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
    }
    @Override public boolean placeBlockAt(ItemStack stack,EntityPlayer player,World world,int x,int y,int z,int side,float hx,float hy,float hz,int meta)
    {
        if(stack==null || stack.stackSize<=0 || player==null || world==null || player.worldObj!=world || player.getHeldItem()!=stack
                || side<0 || side>=6 || y<0 || y>=world.getActualHeight() || !world.blockExists(x,y,z)
                || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64)) return false;
        Block oldBlock=world.getBlock(x,y,z); int oldMeta=world.getBlockMetadata(x,y,z);
        TileEntity oldTile=world.getTileEntity(x,y,z); ItemStack snapshot=stack.copy();
        try
        {
            if(!player.canPlayerEdit(x,y,z,side,stack) || (!world.isRemote && (Protection.cantBreak(player,x,y,z)
                    || Protection.cantInteract(player,stack,x,y,z,side))) || !player.canPlayerEdit(x,y,z,side,stack)) return false;
            if(player.worldObj!=world || player.getHeldItem()!=stack || !ItemStack.areItemStacksEqual(stack,snapshot)
                    || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64) || !world.blockExists(x,y,z)
                    || world.getBlock(x,y,z)!=oldBlock || world.getBlockMetadata(x,y,z)!=oldMeta || world.getTileEntity(x,y,z)!=oldTile) return false;
        }
        catch(RuntimeException failure) { return false; }
        if(!super.placeBlockAt(stack,player,world,x,y,z,side,hx,hy,hz,meta)) return false;
        if(!world.isRemote && world.blockExists(x,y,z) && world.getBlock(x,y,z)==field_150939_a)
        {
            TileEntity tile=world.getTileEntity(x,y,z);
            if(tile instanceof TileEntityGunTurretPrototype) { ((TileEntityGunTurretPrototype)tile).setOwner(player); tile.markDirty(); }
        }
        return true;
    }
}
