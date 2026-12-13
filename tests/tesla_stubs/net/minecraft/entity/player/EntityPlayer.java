package net.minecraft.entity.player;
public class EntityPlayer extends net.minecraft.entity.EntityLivingBase {
 public boolean edit=true; public double distance; public int denyX=Integer.MAX_VALUE,denyY,denyZ; public Runnable editHook;
 public double getDistanceSq(double x,double y,double z){return x==farX+.5 && y==farY+.5 && z==farZ+.5?65:distance;} public int farX=Integer.MAX_VALUE,farY,farZ; public final Capabilities capabilities=new Capabilities(); public static class Capabilities {public boolean isCreativeMode;}
 public final Inventory inventory=new Inventory();
 public net.minecraft.item.ItemStack getHeldItem(){return inventory.held;}
 public static class Inventory { public int currentItem; public net.minecraft.item.ItemStack held; public void setInventorySlotContents(int slot,net.minecraft.item.ItemStack stack){held=stack;} public void markDirty(){} }
 public boolean canPlayerEdit(int x,int y,int z,int side,Object held){if(editHook!=null)editHook.run();return edit && !(x==denyX && y==denyY && z==denyZ);}
}
