package blusunrize.immersiveengineering.common.blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
public abstract class TileEntityIEBase extends TileEntity {
 public abstract void readCustomNBT(NBTTagCompound tag,boolean desc);
 public abstract void writeCustomNBT(NBTTagCompound tag,boolean desc);
}
