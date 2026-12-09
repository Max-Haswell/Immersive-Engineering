package com.gamerforea.immersiveengineering;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
public class Protection {
    public static Runnable hook;
    public static int blockedX=999,blockedY=999,blockedZ=999;
    public static boolean cantBreak(EntityPlayer p,int x,int y,int z) { if(hook!=null)hook.run(); return x==blockedX&&y==blockedY&&z==blockedZ; }
    public static boolean cantInteract(EntityPlayer p,ItemStack s,int x,int y,int z,int side) { return cantBreak(p,x,y,z); }
}
