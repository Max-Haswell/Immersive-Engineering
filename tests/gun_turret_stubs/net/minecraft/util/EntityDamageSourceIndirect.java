package net.minecraft.util;
import net.minecraft.entity.Entity;
public class EntityDamageSourceIndirect extends DamageSource {
 public final Entity direct,indirect;
 public EntityDamageSourceIndirect(String type,Entity direct,Entity indirect){super(type);this.direct=direct;this.indirect=indirect;}
}
