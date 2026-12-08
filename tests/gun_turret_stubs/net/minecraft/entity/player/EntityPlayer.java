package net.minecraft.entity.player;
public class EntityPlayer extends net.minecraft.entity.EntityLivingBase {
 public Object openContainer; public boolean edit=true; public double distance;
 public double getDistanceSq(double x,double y,double z){return distance;}
 public final Inventory inventory=new Inventory();
 public net.minecraft.item.ItemStack getHeldItem(){return inventory.held;}
 public static class Inventory { public int currentItem; public net.minecraft.item.ItemStack held; public Runnable onSet; public void setInventorySlotContents(int slot,net.minecraft.item.ItemStack stack){held=stack;if(onSet!=null)onSet.run();} public void markDirty(){} }
 public boolean canPlayerEdit(int x,int y,int z,int side,Object held){return edit;}
}
