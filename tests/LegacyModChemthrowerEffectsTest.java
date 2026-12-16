import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.compat.LegacyModChemthrowerEffects;
import net.minecraft.potion.*;
public class LegacyModChemthrowerEffectsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void effect(String name,Potion potion,int duration,int amplifier){PotionEffect p=ChemthrowerHandler.getEffect(name).potions[0];check(p.id==potion.id && p.duration==duration && p.amplifier==amplifier);}
 public static void main(String[] args){
  LegacyModChemthrowerEffects.forestry();LegacyModChemthrowerEffects.enderIO();LegacyModChemthrowerEffects.tConstruct();
  effect("for.honey",IEPotions.sticky,60,1);effect("juice",IEPotions.sticky,40,0);effect("cloud_seed_concentrated",Potion.blindness,40,0);effect("nutrient_distillation",Potion.confusion,80,1);
  effect("glue",IEPotions.sticky,100,1);effect("slime.blue",IEPotions.sticky,100,1);
  check(ChemthrowerHandler.flammable.contains("bioethanol") && ChemthrowerHandler.flammable.contains("bioEthanol"));
  ChemthrowerEffect_Potion prior=new ChemthrowerEffect_Potion(null,0,Potion.jump,1,0);ChemthrowerHandler.registerEffect("juice",prior);
  LegacyModChemthrowerEffects.forestry();check(ChemthrowerHandler.getEffect("juice")==prior && ChemthrowerHandler.effects.size()==6);
  ChemthrowerHandler.registerEffect("slime.blue",prior);ChemthrowerHandler.registerEffect("nutrient_distillation",prior);
  LegacyModChemthrowerEffects.tConstruct();LegacyModChemthrowerEffects.enderIO();
  check(ChemthrowerHandler.getEffect("slime.blue")==prior && ChemthrowerHandler.getEffect("nutrient_distillation")==prior && ChemthrowerHandler.effects.size()==6);
 }
}
