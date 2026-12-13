package net.minecraft.entity.player;
import net.minecraft.world.World;import net.minecraft.item.ItemStack;
public class EntityPlayer {
 public World worldObj;public ItemStack held;public double distance;public boolean edit=true;public Runnable hook;
 public boolean isDead;public static class Capabilities{public boolean isCreativeMode;}public final Capabilities capabilities=new Capabilities();
 public static class Inventory{public int currentItem;}public final Inventory inventory=new Inventory();
 public ItemStack getHeldItem(){return held;}public double getDistanceSq(double x,double y,double z){return distance;}
 public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack item){if(hook!=null)hook.run();return edit;}
}
