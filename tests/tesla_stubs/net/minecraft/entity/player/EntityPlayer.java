package net.minecraft.entity.player;
public class EntityPlayer extends net.minecraft.entity.Entity {
 public boolean edit=true; public double distance;
 public double getDistanceSq(double x,double y,double z){return distance;}
 public Object getHeldItem(){return null;}
 public boolean canPlayerEdit(int x,int y,int z,int side,Object held){return edit;}
}
