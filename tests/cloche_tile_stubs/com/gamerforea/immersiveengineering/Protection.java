package com.gamerforea.immersiveengineering;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
public class Protection {
 public static int ownerAssignments;
 public static final class TileOwner {
  private boolean owned; public TileOwner(net.minecraft.tileentity.TileEntity t) {}
  public void setRealPlayer(EntityPlayer p){ if(p!=null){owned=true;ownerAssignments++;} }
  public boolean hasOwner(){ return owned; }
  public boolean canInteract(ItemStack s,int x,int y,int z,int side){ return owned && !cantInteract(null,s,x,y,z,side); }
  public void readFromNBT(net.minecraft.nbt.NBTTagCompound n){owned=n.getBoolean("owned");}
  public void writeToNBT(net.minecraft.nbt.NBTTagCompound n){n.setBoolean("owned",owned);}
 }
 public static boolean deny; public static String deniedPosition; public static Runnable hook;
 public static boolean cantInteract(EntityPlayer p,ItemStack s,int x,int y,int z,int side){if(hook!=null)hook.run();return deny || (x+","+y+","+z).equals(deniedPosition);}
}
