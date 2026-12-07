package net.minecraft.item;
import java.util.Collections;
import java.util.List;
import net.minecraft.potion.PotionEffect;
/** Focused 1.7.10 effect double using low metadata bits, duration and amplifier flags. */
public class ItemPotion extends Item {
 public List<?> getEffects(int meta) {
  int kind=meta&15, id;
  switch(kind) {
   case 1:id=5;break; case 2:id=1;break; case 3:id=2;break; case 4:id=4;break;
   case 5:id=3;break; case 6:id=7;break; case 8:id=12;break; case 9:id=6;break;
   case 10:id=9;break; case 12:id=10;break; case 13:id=8;break; case 14:id=11;break;
   default:return null;
  }
  boolean canAmplify=kind==1||kind==2||kind==4||kind==5||kind==9||kind==12;
  int amplifier=canAmplify && (meta&32)!=0?1:0;
  int duration=(meta&64)!=0?200:100;
  if (id==3 || id==10) duration=1; // instant effects do not become longer
  else if ((meta&16384)!=0) duration=duration*3/4;
  return Collections.singletonList(new PotionEffect(id,duration,amplifier));
 }
}
