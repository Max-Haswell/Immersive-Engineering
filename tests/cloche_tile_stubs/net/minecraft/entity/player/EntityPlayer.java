package net.minecraft.entity.player;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
 public Object openContainer; public World worldObj; public InventoryPlayer inventory=new InventoryPlayer(); public boolean edit=true; public double distance;
 public ItemStack getHeldItem(){return inventory.items[inventory.currentItem];}
 public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack s){return edit;}
 public double getDistanceSq(double x,double y,double z){return distance;}
}
