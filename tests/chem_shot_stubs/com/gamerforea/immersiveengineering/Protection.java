package com.gamerforea.immersiveengineering;
public class Protection {
 public static class Owner {
  public static int blockedX=999,blockedY=999,blockedZ=999; public static boolean denyDamage;
  public Owner(Object profile,net.minecraft.entity.Entity e){} public void setRealPlayer(net.minecraft.entity.player.EntityPlayer p){}
  public void writeToNBT(net.minecraft.nbt.NBTTagCompound n){} public void readFromNBT(net.minecraft.nbt.NBTTagCompound n){}
  public boolean cantDamage(net.minecraft.entity.Entity e){return denyDamage;}
  public boolean cantBreak(int x,int y,int z){return x==blockedX && y==blockedY && z==blockedZ;}
 }
}
