package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.common.util.IEPotions;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** Entity-only adaptations of additional 1.12 Thermal effects for 1.7.10. */
public final class ThermalChemthrowerEffects
{
    private ThermalChemthrowerEffects() {}
    private static void add(String fluid, ChemthrowerEffect_Potion effect, boolean flammable)
    {
        if(ChemthrowerHandler.getEffect(fluid)==null)ChemthrowerHandler.registerEffect(fluid,effect);
        if(flammable)ChemthrowerHandler.registerFlammable(fluid);
    }
    public static void register()
    {
        add("crude_oil",new ChemthrowerEffect_Potion(null,0,
                new PotionEffect(IEPotions.flammable.id,140,0),new PotionEffect(Potion.blindness.id,80,1)),true);
        add("refined_oil",new ChemthrowerEffect_Potion(null,0,IEPotions.flammable,100,1),true);
        add("tree_oil",new ChemthrowerEffect_Potion(null,0,IEPotions.flammable,120,0),true);
        add("resin",new ChemthrowerEffect_Potion(null,0,IEPotions.sticky,100,1),false);
        // Minecraft 1.7.10 has no vanilla Glowing potion effect.
        add("glowstone",new ChemthrowerEffect_Potion(null,0,
                new PotionEffect(Potion.moveSpeed.id,120,0),new PotionEffect(Potion.jump.id,120,0)),false);
        add("aerotheum",new ChemthrowerEffect_Potion(null,0,
                new PotionEffect(Potion.invisibility.id,60,0),new PotionEffect(Potion.waterBreathing.id,300,0)),false);
        // Deliberately omit the original block-to-gravel effect until it has permission handling.
        add("petrotheum",new ChemthrowerEffect_Potion(null,0,
                new PotionEffect(Potion.digSpeed.id,300,2),new PotionEffect(Potion.nightVision.id,300,0),
                new PotionEffect(Potion.resistance.id,300,1)),false);
    }
}
