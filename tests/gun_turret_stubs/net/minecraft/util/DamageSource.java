package net.minecraft.util;
public class DamageSource {
 public String damageType; public boolean bypass,projectile;
 protected DamageSource(String t){damageType=t;}
 public DamageSource setDamageBypassesArmor(){bypass=true;return this;}
 public DamageSource setProjectile(){projectile=true;return this;}
 public String getDamageType(){return damageType;}
}
