package net.minecraft.entity;
import net.minecraft.util.DamageSource;
public class EntityLivingBase extends Entity { public float health=20; public float getHealth(){return health;} public int attacks; public float damage; public String type; public boolean attackEntityFrom(DamageSource source,float amount){attacks++;damage=amount;type=source.getDamageType();return true;} }
