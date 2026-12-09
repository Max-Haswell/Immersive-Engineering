package net.minecraft.entity;
import java.util.HashMap;import net.minecraft.world.World;import net.minecraft.nbt.NBTTagCompound;import net.minecraft.util.DamageSource;import net.minecraft.entity.player.EntityPlayer;
public class Entity {
 public World worldObj; public boolean isDead,onGround; public double posX,posY,posZ,motionX,motionY,motionZ; protected DataWatcher dataWatcher=new DataWatcher();
 public Entity(World w){worldObj=w;entityInit();} protected void entityInit(){} protected void setSize(float a,float b){} public boolean canBeCollidedWith(){return false;} public void onUpdate(){} public void moveEntity(double x,double y,double z){}
 protected void readEntityFromNBT(NBTTagCompound n){} protected void writeEntityToNBT(NBTTagCompound n){} public boolean interactFirst(EntityPlayer p){return false;} public boolean attackEntityFrom(DamageSource s,float d){return false;} public void setDead(){isDead=true;}
 public static class DataWatcher {HashMap<Integer,Object> values=new HashMap<Integer,Object>(); public void addObject(int k,Object v){values.put(k,v);} public void updateObject(int k,Object v){values.put(k,v);} public int getWatchableObjectInt(int k){return (Integer)values.get(k);} public float getWatchableObjectFloat(int k){return (Float)values.get(k);} public byte getWatchableObjectByte(int k){return (Byte)values.get(k);} }
}
