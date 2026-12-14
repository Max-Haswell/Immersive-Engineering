package blusunrize.immersiveengineering.common.util.compat;

import forestry.api.fuels.EngineBronzeFuel;
import forestry.api.fuels.FuelManager;
import net.minecraftforge.fluids.Fluid;

/** Defensively register biodiesel without overwriting an existing engine fuel. */
public final class ForestryBiodieselFuel {
    private ForestryBiodieselFuel() {}
    public static boolean register(Fluid fluid,float multiplier) {
        if(fluid==null || FuelManager.bronzeEngineFuel==null || Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier<=0)return false;
        double duration=2500d*multiplier;
        if(duration<1 || duration>Integer.MAX_VALUE || FuelManager.bronzeEngineFuel.containsKey(fluid))return false;
        FuelManager.bronzeEngineFuel.put(fluid,new EngineBronzeFuel(fluid,50,(int)duration,1));
        return true;
    }
}
