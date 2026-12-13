package net.minecraft.tileentity;
import net.minecraft.world.World;
public class TileEntity {
 private World worldObj;public int xCoord,yCoord,zCoord;public boolean invalid;public int dirty;
 public World getWorldObj(){return worldObj;}
 public void setWorldObj(World world){worldObj=world;}
 public void markDirty(){dirty++;}
 public boolean canUpdate(){return true;} public void invalidate(){} public void onChunkUnload(){}
 public boolean isInvalid(){return invalid;}
}
