package net.minecraft.entity.player;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
    public boolean edit = true, isDead;
    public static class Capabilities { public boolean isCreativeMode; }
    public final Capabilities capabilities=new Capabilities();
    public net.minecraft.world.World worldObj;
    public double distance;
    public float rotationYaw;
    public double getDistanceSq(double x,double y,double z) { return distance; }
    public static class Inventory { public int currentItem; }
    public final Inventory inventory=new Inventory();
    public ItemStack held; public boolean sneaking; public int guiOpens;
    public ItemStack getHeldItem() { return held; }
    public boolean isSneaking() { return sneaking; }
    public void openGui(Object mod,int id,net.minecraft.world.World world,int x,int y,int z) { guiOpens++; }
    public void addChatMessage(net.minecraft.util.ChatComponentTranslation msg) {}
    public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack held) { return edit; }
}
