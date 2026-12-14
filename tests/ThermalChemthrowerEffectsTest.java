import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.common.util.compat.ThermalChemthrowerEffects;
import net.minecraft.potion.*;
import blusunrize.immersiveengineering.common.util.IEPotions;
public class ThermalChemthrowerEffectsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void effect(String name,int index,Potion potion,int time,int amplifier){PotionEffect p=ChemthrowerHandler.getEffect(name).potions[index];check(p.id==potion.id && p.duration==time && p.amplifier==amplifier);}
 public static void main(String[] args){
  ChemthrowerEffect_Potion prior=new ChemthrowerEffect_Potion(null,0,Potion.jump,1,0);
  ChemthrowerHandler.registerEffect("refined_oil",prior);ThermalChemthrowerEffects.register();
  check(ChemthrowerHandler.effects.size()==7 && ChemthrowerHandler.getEffect("refined_oil")==prior);
  check(ChemthrowerHandler.flammable.size()==3 && ChemthrowerHandler.flammable.contains("crude_oil") && ChemthrowerHandler.flammable.contains("tree_oil") && ChemthrowerHandler.flammable.contains("refined_oil"));
  effect("crude_oil",0,IEPotions.flammable,140,0);effect("tree_oil",0,IEPotions.flammable,120,0);effect("resin",0,IEPotions.sticky,100,1);
  effect("crude_oil",1,Potion.blindness,80,1);effect("glowstone",0,Potion.moveSpeed,120,0);effect("glowstone",1,Potion.jump,120,0);
  effect("aerotheum",0,Potion.invisibility,60,0);effect("aerotheum",1,Potion.waterBreathing,300,0);
  effect("petrotheum",0,Potion.digSpeed,300,2);effect("petrotheum",1,Potion.nightVision,300,0);effect("petrotheum",2,Potion.resistance,300,1);
  ThermalChemthrowerEffects.register();check(ChemthrowerHandler.effects.size()==7 && ChemthrowerHandler.flammable.size()==3);
 }
}
