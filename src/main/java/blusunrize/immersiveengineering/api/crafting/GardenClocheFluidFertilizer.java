package blusunrize.immersiveengineering.api.crafting;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Optional nutrient liquids for the 1.7.10 cloche; register identically on client and server. */
public final class GardenClocheFluidFertilizer
{
	private static final Map<Fluid, Float> ENTRIES = new IdentityHashMap<Fluid, Float>();
	private GardenClocheFluidFertilizer() {}
	/** First registration wins; vanilla water remains the baseline. */
	public static synchronized void register(Fluid fluid, float multiplier)
	{
		if (fluid == null || fluid == FluidRegistry.WATER || Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier < 1f || multiplier > 4f)
			throw new IllegalArgumentException("Invalid cloche fluid fertilizer");
		if (!ENTRIES.containsKey(fluid)) ENTRIES.put(fluid, multiplier);
	}
	/** Zero means that this fluid cannot be used by the cloche. */
	public static synchronized float findMultiplier(Fluid fluid)
	{
		if (fluid == null) return 0f;
		if (fluid == FluidRegistry.WATER) return 1f;
		Float value = ENTRIES.get(fluid);
		return value == null ? 0f : value;
	}
}
