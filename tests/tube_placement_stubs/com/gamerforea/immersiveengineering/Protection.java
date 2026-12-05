package com.gamerforea.immersiveengineering;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
public class Protection {
 public static String denied="";
 public static boolean cantBreak(EntityPlayer p,int x,int y,int z){return denied.equals(World.key(x,y,z));}
 public static boolean cantInteract(EntityPlayer p,ItemStack s,int x,int y,int z,int side){return denied.equals(World.key(x,y,z));}
}
