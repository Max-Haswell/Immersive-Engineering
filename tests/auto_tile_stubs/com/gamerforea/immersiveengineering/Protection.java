package com.gamerforea.immersiveengineering;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
public class Protection {
 public static boolean deny; public static String deniedPosition;
 public static boolean cantInteract(EntityPlayer p,ItemStack s,int x,int y,int z,int side){return deny || (x+","+y+","+z).equals(deniedPosition);}
}
