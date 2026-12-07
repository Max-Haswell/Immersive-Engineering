package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public abstract class TileEntityMultiblockPart extends TileEntity {
 public boolean formed,mirrored; public int pos=-1; public int[] offset={0,0,0};
 public void readFromNBT(NBTTagCompound n){xCoord=n.getInteger("x");yCoord=n.getInteger("y");zCoord=n.getInteger("z");readCustomNBT(n,false);}
 public void readCustomNBT(NBTTagCompound n,boolean desc){formed=n.getBoolean("formed"); mirrored=n.getBoolean("mirrored"); pos=n.getInteger("pos"); offset=n.getIntArray("offset");}
 public void writeCustomNBT(NBTTagCompound n,boolean desc){n.setBoolean("formed",formed); n.setBoolean("mirrored",mirrored); n.setInteger("pos",pos); n.setIntArray("offset",offset);}
 public abstract float[] getBlockBounds(); public abstract TileEntityMultiblockPart master(); public abstract ItemStack getOriginalBlock();
}
