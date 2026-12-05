package net.minecraft.tileentity;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
public class TileEntity {
    public World worldObj; public int xCoord,yCoord,zCoord;
    public World getWorldObj() { return worldObj; }
    public void writeToNBT(NBTTagCompound tag) {}
    public void readFromNBT(NBTTagCompound tag) {}
    public void markDirty() {}
}
