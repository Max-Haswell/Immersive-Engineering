package net.minecraft.entity.player;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
    public boolean edit = true;
    public net.minecraft.world.World worldObj;
    public double distance;
    public double getDistanceSq(double x,double y,double z) { return distance; }
    public ItemStack getHeldItem() { return null; }
    public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack held) { return edit; }
}
