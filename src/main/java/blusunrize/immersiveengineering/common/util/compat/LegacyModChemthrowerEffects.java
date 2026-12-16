package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.common.util.IEPotions;
import net.minecraft.potion.Potion;

/** Entity-only 1.12 adaptations, using fluid names verified in the 1.7.10 mods. */
public final class LegacyModChemthrowerEffects
{
    private LegacyModChemthrowerEffects() {}
    private static void add(String name,ChemthrowerEffect_Potion effect)
    {if(ChemthrowerHandler.getEffect(name)==null)ChemthrowerHandler.registerEffect(name,effect);}
    public static void forestry()
    {
        add("for.honey",new ChemthrowerEffect_Potion(null,0,IEPotions.sticky,60,1));
        add("juice",new ChemthrowerEffect_Potion(null,0,IEPotions.sticky,40,0));
        ChemthrowerHandler.registerFlammable("bioethanol");
        // Preserve the historic spelling used by older IE installations.
        ChemthrowerHandler.registerFlammable("bioEthanol");
    }
    public static void enderIO()
    {
        add("cloud_seed_concentrated",new ChemthrowerEffect_Potion(null,0,Potion.blindness,40,0));
        add("nutrient_distillation",new ChemthrowerEffect_Potion(null,0,Potion.confusion,80,1));
    }
    /** Exact 1.7.10 fluid names; never replace another mod's existing effect. */
    public static void tConstruct()
    {
        add("glue",new ChemthrowerEffect_Potion(null,0,IEPotions.sticky,100,1));
        add("slime.blue",new ChemthrowerEffect_Potion(null,0,IEPotions.sticky,100,1));
    }
}
