package net.minecraft.item;
import java.util.List;
import java.util.Collections;
import net.minecraft.potion.PotionEffect;
public class ItemPotion extends Item {
 public List<?> getEffects(int meta){
  if(meta>=101 && meta<=108)return Collections.singletonList(new PotionEffect(meta-100,100,0));
  if(meta>=201 && meta<=208)return Collections.singletonList(new PotionEffect(meta-200,meta==203?100:200,0));
  if(meta>=301 && meta<=308)return Collections.singletonList(new PotionEffect(meta-300,50,meta==303?0:1));
  return null;
 }
}
