package net.minecraft.entity;
import net.minecraft.util.DamageSource;
public class EntityLivingBase extends Entity { public Runnable attackHook; public int attacks,hurtResistantTime; public float damage; public String type; public boolean bypass; public boolean attackResult=true; public float health=20; public float getHealth(){return health;} public boolean attackEntityFrom(DamageSource source,float amount){attacks++;if(attackHook!=null)attackHook.run();damage=amount;type=source.getDamageType();bypass=source.bypass;return attackResult;} }
