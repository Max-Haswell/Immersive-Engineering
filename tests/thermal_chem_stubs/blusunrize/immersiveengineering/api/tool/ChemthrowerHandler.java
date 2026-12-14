package blusunrize.immersiveengineering.api.tool;
import java.util.*;import net.minecraft.potion.*;
public class ChemthrowerHandler {
 public static Map<String,ChemthrowerEffect_Potion> effects=new HashMap<String,ChemthrowerEffect_Potion>();public static Set<String> flammable=new HashSet<String>();
 public static class ChemthrowerEffect_Potion { public PotionEffect[] potions;
  public ChemthrowerEffect_Potion(Object source,float damage,PotionEffect... p){potions=p;}
  public ChemthrowerEffect_Potion(Object source,float damage,Potion p,int d,int a){potions=new PotionEffect[]{new PotionEffect(p.id,d,a)};}
 }
 public static ChemthrowerEffect_Potion getEffect(String f){return effects.get(f);}
 public static void registerEffect(String f,ChemthrowerEffect_Potion e){effects.put(f,e);}
 public static void registerFlammable(String f){flammable.add(f);}
}
