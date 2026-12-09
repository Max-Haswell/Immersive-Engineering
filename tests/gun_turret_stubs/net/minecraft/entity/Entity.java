package net.minecraft.entity;
public class Entity { public int fireSeconds; public void setFire(int seconds){fireSeconds=seconds;}
 public net.minecraft.world.World worldObj; public double posX,posY,posZ,motionX,motionY,motionZ; public boolean isDead,collidable=true; public float height=1.8f,rotationYaw,rotationPitch,prevRotationYaw,prevRotationPitch; public net.minecraft.util.AxisAlignedBB boundingBox;
 public Entity(){} public Entity(net.minecraft.world.World world){worldObj=world;entityInit();}
 protected void entityInit(){} protected void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound tag){} protected void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound tag){}
 public void onUpdate(){} public void setDead(){isDead=true;} public void setSize(float x,float y){height=y;} public void setPosition(double x,double y,double z){posX=x;posY=y;posZ=z;}
 public int getEntityId(){return System.identityHashCode(this);}
 public String registryName="Zombie",name="Monster";public String getCommandSenderName(){return name;}
 public boolean canBeCollidedWith(){return collidable;}
}
