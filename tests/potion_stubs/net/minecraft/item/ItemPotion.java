package net.minecraft.item;
import java.util.List;
import java.util.Collections;
import net.minecraft.potion.PotionEffect;
public class ItemPotion extends Item {
 public List<?> getEffects(int meta){
  meta=meta&~0x4000;
  if(meta==500)return Collections.singletonList(new PotionEffect(12,100,0));
  if(meta==800)return Collections.singletonList(new PotionEffect(12,200,0));
  if(meta>=501 && meta<=708){
   int id=meta%100; int mapped=id==1?9:(id==3||id==4||id==8?10:(id==7?11:12));
   return Collections.singletonList(new PotionEffect(mapped,100,0));
  }
  if(meta>=101 && meta<=108)return Collections.singletonList(new PotionEffect(meta-100,100,0));
  if(meta>=201 && meta<=208)return Collections.singletonList(new PotionEffect(meta-200,meta==203?100:200,0));
  if(meta>=301 && meta<=308)return Collections.singletonList(new PotionEffect(meta-300,50,meta==303?0:1));
  return null;
 }
}
