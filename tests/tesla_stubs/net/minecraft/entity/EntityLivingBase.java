package net.minecraft.entity;
import net.minecraft.util.DamageSource;
public class EntityLivingBase extends Entity { public int attacks; public float damage; public String type; public boolean attackEntityFrom(DamageSource source,float amount){attacks++;damage=amount;type=source.getDamageType();return true;} }
