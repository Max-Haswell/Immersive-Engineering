package net.minecraft.potion;
public class PotionHelper {
 public static int applyIngredient(int meta,String effect){
  if(meta==0 && effect.equals("wart"))return 16;
  if(meta!=16)return meta;
  String[] effects={"sugar","magma","melon","spider","ghast","blaze","carrot","fish"};
  for(int i=0;i<effects.length;i++)if(effects[i].equals(effect))return 101+i;
  return meta;
 }
}
