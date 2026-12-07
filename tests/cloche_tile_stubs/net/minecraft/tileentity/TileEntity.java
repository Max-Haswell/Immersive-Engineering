package net.minecraft.tileentity;
import net.minecraft.world.World;
import net.minecraft.block.Block;
public class TileEntity {
 public World worldObj; public int xCoord,yCoord,zCoord; public int dirty;
 public net.minecraft.util.AxisAlignedBB getRenderBoundingBox(){return null;}
 public void readFromNBT(net.minecraft.nbt.NBTTagCompound n){xCoord=n.getInteger("x");yCoord=n.getInteger("y");zCoord=n.getInteger("z");}
 public void updateEntity() {} public void markDirty() {dirty++;}
 public Block getBlockType(){return worldObj.getBlock(xCoord,yCoord,zCoord);}
 public int getBlockMetadata(){return worldObj.getBlockMetadata(xCoord,yCoord,zCoord);}
}
