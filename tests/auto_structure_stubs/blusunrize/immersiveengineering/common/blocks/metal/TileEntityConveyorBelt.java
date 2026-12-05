package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntityConveyorBelt extends TileEntity {
 public boolean transportUp, transportDown, dropping; public int facing=2, extra;
 public void writeToNBT(NBTTagCompound n) { n.setBoolean("up",transportUp); n.setBoolean("down",transportDown); n.setBoolean("drop",dropping); n.setInteger("facing",facing); n.setInteger("extra",extra); }
 public void readFromNBT(NBTTagCompound n) { transportUp=n.getBoolean("up"); transportDown=n.getBoolean("down"); dropping=n.getBoolean("drop"); facing=n.getInteger("facing"); extra=n.getInteger("extra"); }
}
