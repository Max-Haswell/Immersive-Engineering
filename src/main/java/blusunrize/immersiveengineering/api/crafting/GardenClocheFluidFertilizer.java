package blusunrize.immersiveengineering.api.crafting;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Optional nutrient liquids for the 1.7.10 cloche; register identically on client and server. */
public final class GardenClocheFluidFertilizer
{
	private static final Map<Fluid, Entry> ENTRIES = new IdentityHashMap<Fluid, Entry>();
	private GardenClocheFluidFertilizer() {}
	/** First registration wins; vanilla water remains the baseline. */
	public static synchronized void register(Fluid fluid, float multiplier)
	{
		registerEntry(createEntry(fluid,multiplier));
	}
	/** A registration token identifies exactly the entry owned by an integration. */
	public static final class Entry
	{
		private final Fluid fluid; private final float multiplier;
		private Entry(Fluid fluid,float multiplier) { this.fluid=fluid; this.multiplier=multiplier; }
	}
	public static Entry createEntry(Fluid fluid, float multiplier)
	{
		if (fluid == null || fluid == FluidRegistry.WATER || Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier < 1f || multiplier > 4f)
			throw new IllegalArgumentException("Invalid cloche fluid fertilizer");
		return new Entry(fluid,multiplier);
	}
	/** First registration wins. Returns false without changing the existing owner. */
	public static synchronized boolean registerEntry(Entry entry)
	{
		if (entry==null || ENTRIES.containsKey(entry.fluid)) return false;
		ENTRIES.put(entry.fluid,entry); return true;
	}
	/** Never remove another registration for the same fluid. */
	public static synchronized boolean removeEntry(Entry entry)
	{
		if (entry==null || ENTRIES.get(entry.fluid)!=entry) return false;
		ENTRIES.remove(entry.fluid); return true;
	}

	/** Registration token for an optional fluid, or null for water and unknown fluids. */
	public static synchronized Entry getEntry(Fluid fluid) { return fluid==null ? null : ENTRIES.get(fluid); }

	/** Zero means that this fluid cannot be used by the cloche. */
	public static synchronized float findMultiplier(Fluid fluid)
	{
		if (fluid == null) return 0f;
		if (fluid == FluidRegistry.WATER) return 1f;
		Entry value = ENTRIES.get(fluid);
		return value == null ? 0f : value.multiplier;
	}
}
