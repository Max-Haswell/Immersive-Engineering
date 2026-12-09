package net.minecraft.entity; import net.minecraft.util.DamageSource;
public class Entity { public net.minecraft.world.World worldObj;public double posX,posY,posZ;public boolean isDead; public int hurtResistantTime,fire; public boolean attackEntityFrom(DamageSource source,float amount){return true;} public void setFire(int n){fire=n;} }
