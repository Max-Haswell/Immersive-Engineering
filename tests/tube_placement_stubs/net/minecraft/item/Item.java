package net.minecraft.item;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
public class Item {
 public Item setUnlocalizedName(String s){return this;} public Item setTextureName(String s){return this;}
 public Item setCreativeTab(Object tab){return this;} public Item setMaxStackSize(int n){return this;}
 public boolean onItemUse(ItemStack stack,EntityPlayer p,World w,int x,int y,int z,int side,float hx,float hy,float hz){return false;}
}
