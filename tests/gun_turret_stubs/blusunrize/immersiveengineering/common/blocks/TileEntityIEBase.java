package blusunrize.immersiveengineering.common.blocks;
public abstract class TileEntityIEBase extends net.minecraft.tileentity.TileEntity {
 public abstract void readCustomNBT(net.minecraft.nbt.NBTTagCompound n,boolean d);
 public abstract void writeCustomNBT(net.minecraft.nbt.NBTTagCompound n,boolean d);
}
