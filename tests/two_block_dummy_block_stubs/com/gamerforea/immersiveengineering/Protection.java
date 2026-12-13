package com.gamerforea.immersiveengineering;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.item.ItemStack;
public class Protection {
 public static int x=999,y=999,z=999,calls;public static Runnable hook;public static boolean fail;
 public static boolean cantBreak(EntityPlayer p,int a,int b,int c){calls++;if(hook!=null)hook.run();if(fail)throw new IllegalStateException();return x==a && y==b && z==c;}
 public static boolean cantInteract(EntityPlayer p,ItemStack s,int a,int b,int c,int side){return cantBreak(p,a,b,c);}
}
