package net.minecraft.tileentity;
import net.minecraft.world.World;
public class TileEntity {
 public World worldObj;public int xCoord,yCoord,zCoord;public boolean invalid;
 public boolean isInvalid(){return invalid;}
}
