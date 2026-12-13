package com.gamerforea.immersiveengineering;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
public class Protection {
 public static int ownerAssignments,denyX=Integer.MAX_VALUE,denyY,denyZ;
 public static boolean deny,denyDamage; public static Runnable hook,interactHook;
 public static boolean cantInteract(EntityPlayer p,Object stack,int x,int y,int z,int side){if(interactHook!=null)interactHook.run();return deny || (x==denyX && y==denyY && z==denyZ);}
 public static final class TileOwner {
  boolean owned; int ownerIdentity; public TileOwner(net.minecraft.tileentity.TileEntity tile){}
  public void setRealPlayer(EntityPlayer p){if(p!=null){owned=true;ownerAssignments++;ownerIdentity=System.identityHashCode(p);}} public boolean hasOwner(){return owned;}
  public boolean canInteract(Object stack,int x,int y,int z,int side){if(interactHook!=null)interactHook.run();return owned && !deny && !(x==denyX && y==denyY && z==denyZ);}
  public boolean canDamage(Entity target){if(hook!=null)hook.run();return owned && !denyDamage;}
  public void writeToNBT(NBTTagCompound n){n.setBoolean("owner",owned);n.setInteger("ownerIdentity",ownerIdentity);} public void readFromNBT(NBTTagCompound n){owned=n.getBoolean("owner");ownerIdentity=n.getInteger("ownerIdentity");}
 }
}
