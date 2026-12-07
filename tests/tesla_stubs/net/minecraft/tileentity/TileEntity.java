package net.minecraft.tileentity;
public class TileEntity { public net.minecraft.world.World worldObj; public int xCoord,yCoord,zCoord,dirty; public void readFromNBT(net.minecraft.nbt.NBTTagCompound n){} public void markDirty(){dirty++;} public void updateEntity(){} }
