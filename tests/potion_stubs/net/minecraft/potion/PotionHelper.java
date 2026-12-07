package net.minecraft.potion;
public class PotionHelper { public static int applyIngredient(int meta,String effect){return meta==0 && "wart".equals(effect) ? 16 : 0;} }
