package net.minecraft.tileentity;
public class TileEntity { public net.minecraft.world.World worldObj; public int xCoord,yCoord,zCoord,dirty; public net.minecraft.world.World getWorldObj(){return worldObj;} public void markDirty(){dirty++;} public net.minecraft.util.AxisAlignedBB getRenderBoundingBox(){return null;} public void updateEntity(){} }
