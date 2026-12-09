package net.minecraft.item; import java.util.*; import net.minecraft.potion.PotionEffect;
public class ItemPotion { public List<?> getEffects(int meta){return meta==42 ? Arrays.asList(new PotionEffect(1,101,1)) : null;} }
