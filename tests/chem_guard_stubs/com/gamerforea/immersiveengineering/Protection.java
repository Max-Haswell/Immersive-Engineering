package com.gamerforea.immersiveengineering;
public final class Protection {
 public static final class Owner {
  public int blockedX=1000,blockedY=1000,blockedZ=1000; public Runnable callback; public int calls;
  public boolean cantDamage(net.minecraft.entity.Entity target){if(callback!=null)callback.run();return false;}
  public boolean cantBreak(int x,int y,int z){calls++;if(callback!=null)callback.run();return x==blockedX && y==blockedY && z==blockedZ;}
 }
}
