package net.minecraft.entity;
public class Entity { public net.minecraft.world.World worldObj; public double posX,posY,posZ; public boolean isDead,collidable=true; public float height=1.8f; public net.minecraft.util.AxisAlignedBB boundingBox;
 public int getEntityId(){return System.identityHashCode(this);}
 public String name="Monster";public String getCommandSenderName(){return name;}
 public boolean canBeCollidedWith(){return collidable;}
}
