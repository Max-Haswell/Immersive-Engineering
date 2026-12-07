package net.minecraft.potion;
/** Narrow test double for 1.7.10's vanilla ingredient bit rules; not a full PotionHelper. */
public class PotionHelper {
 public static int calcPotionLiquidColor(java.util.Collection<PotionEffect> effects){return effects.iterator().next().getPotionID()*0x010101;}
 public static int applyIngredient(int meta,String effect) {
  int kind=0;
  if(effect.equals("wart")) return meta|16;
  if(effect.equals("gunpowder")) return (meta&8192)==0 ? 0 : (meta|16384)&~8192;
  if(effect.equals("redstone")) return (meta&~(32|128))|64;
  if(effect.equals("glowstone")) return (meta&~(64|128))|32;
  if(effect.equals("fermented")) return (meta&~(1|16))|8|8192;
  if(effect.equals("sugar")) kind=2;
  else if(effect.equals("magma")) kind=3;
  else if(effect.equals("melon")) kind=5;
  else if(effect.equals("spider")) kind=4;
  else if(effect.equals("ghast")) kind=1;
  else if(effect.equals("blaze")) kind=9;
  else if(effect.equals("carrot")) kind=6;
  else if(effect.equals("fish")) kind=13;
  else return meta;
  int updated=(meta&~15)|kind;
  if ((updated&16)==0) updated=0;
  return (updated&~16)|8192;
 }
}
