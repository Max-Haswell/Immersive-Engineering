package net.minecraft.entity;
public class Entity { public net.minecraft.world.World worldObj; public double posX,posY,posZ; public boolean isDead,collidable=true; public float height=1.8f; public net.minecraft.util.AxisAlignedBB boundingBox;
 public boolean canBeCollidedWith(){return collidable;}
}
