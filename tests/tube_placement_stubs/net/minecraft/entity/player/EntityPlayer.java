package net.minecraft.entity.player;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
 public World worldObj; public float rotationYaw; public double distance; public boolean edit=true;
 public ItemStack held; public ItemStack getHeldItem(){return held;}
 public Capabilities capabilities=new Capabilities(); public static class Capabilities { public boolean isCreativeMode; }
 public double getDistanceSq(double x,double y,double z){return distance;}
 public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack stack){return edit;}
}
