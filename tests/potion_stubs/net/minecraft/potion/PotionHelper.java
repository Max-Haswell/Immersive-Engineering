package net.minecraft.potion;
public class PotionHelper {
 public static int calcPotionLiquidColor(java.util.Collection<PotionEffect> effects){return effects.iterator().next().getPotionID()*0x010101;}
 public static int applyIngredient(int meta,String effect){
  if(effect.equals("gunpowder") && meta==16)return meta;
  if(effect.equals("gunpowder") && meta>0 && (meta&0x4000)==0)return meta|0x4000;
  if((meta&0x4000)!=0) return applyIngredient(meta&~0x4000,effect)|0x4000;
  if(meta==0 && effect.equals("wart"))return 16;
  if((meta==0 || meta==16) && effect.equals("fermented"))return 500;
  if(meta==500 && effect.equals("redstone"))return 800;
  if(effect.equals("fermented") && meta>=101 && meta<=308 && meta%100>0 && meta%100<=8)return meta+400;
  if(meta==16){
   String[] effects={"sugar","magma","melon","spider","ghast","blaze","carrot","fish"};
   for(int i=0;i<effects.length;i++)if(effects[i].equals(effect))return 101+i;
  }
  if(meta>=101 && meta<=108 && effect.equals("redstone"))return meta+100;
  if(meta>=101 && meta<=108 && effect.equals("glowstone"))return meta+200;
  if(meta>=301 && meta<=308 && effect.equals("redstone"))return meta-100;
  if(meta>=201 && meta<=208 && effect.equals("glowstone"))return meta+100;
  return meta;
 }
}
