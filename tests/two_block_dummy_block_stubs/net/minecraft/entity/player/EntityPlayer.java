package net.minecraft.entity.player;
import net.minecraft.world.World;import net.minecraft.item.ItemStack;
public class EntityPlayer {
 public static class Profile {public java.util.UUID id=java.util.UUID.randomUUID();public String name="tester";public java.util.UUID getId(){return id;}public String getName(){return name;}}
 public Profile profile=new Profile();public Profile getGameProfile(){return profile;}
 public World worldObj;public ItemStack held;public double distance;public float rotationYaw;public boolean edit=true,isDead;public Runnable hook;
 public static class Inventory{public int currentItem;}public final Inventory inventory=new Inventory();
 public static class Capabilities{public boolean isCreativeMode;}public final Capabilities capabilities=new Capabilities();
 public ItemStack getHeldItem(){return held;}public double getDistanceSq(double x,double y,double z){return distance;}
 public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack item){if(hook!=null)hook.run();return edit;}
}
