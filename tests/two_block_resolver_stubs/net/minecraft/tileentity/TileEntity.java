package net.minecraft.tileentity;
import net.minecraft.world.World;
public class TileEntity {
 private World worldObj;public int xCoord,yCoord,zCoord;public boolean invalid;
 public World getWorldObj(){return worldObj;}
 public void setWorldObj(World world){worldObj=world;}
 public boolean canUpdate(){return true;}
 public boolean isInvalid(){return invalid;}
}
