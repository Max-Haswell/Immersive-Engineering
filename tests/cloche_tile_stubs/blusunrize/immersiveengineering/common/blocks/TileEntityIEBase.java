package blusunrize.immersiveengineering.common.blocks;
import net.minecraft.nbt.NBTTagCompound;import net.minecraft.tileentity.TileEntity;
public abstract class TileEntityIEBase extends TileEntity {
 public void readFromNBT(NBTTagCompound n){super.readFromNBT(n);readCustomNBT(n,false);}
 public abstract void readCustomNBT(NBTTagCompound n,boolean desc);
 public abstract void writeCustomNBT(NBTTagCompound n,boolean desc);
}
