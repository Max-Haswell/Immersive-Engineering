package blusunrize.immersiveengineering.common.blocks.metal;

/** Arithmetic shared by the cloche and its regression tests. */
public final class GardenClocheLogic
{
	private GardenClocheLogic() {}
	/** Metadata 1 and 2 are upper sections; 0 and 3 are standalone/base. */
	public static int partOffset(int metadata) { return metadata == 1 || metadata == 2 ? metadata : 0; }
	public static int advance(int progress, boolean fertilized, int required)
	{
		if (required <= 0) return 0;
		return (int)Math.min((long)required, (long)Math.max(0, progress) + (fertilized ? 2 : 1));
	}
	public static int grow(int progress, boolean stem, boolean fertilized, int required)
	{
		if (required <= 0) return 0;
		return grow(progress, stem, fertilized ? 1.25f : 1f, required);
	}
	public static int grow(int progress, boolean stem, float multiplier, int required)
	{ return grow(progress,stem,multiplier,100,required); }
	public static int grow(int progress, boolean stem, float multiplier, int speedPercent, int required)
	{
		if (required <= 0) return 0;
		int amount=step(progress,stem,multiplier,speedPercent,required);
		return (int)Math.min((long)required, (long)Math.max(0, progress) + amount);
	}
	private static int step(int progress,boolean stem,float multiplier,int speedPercent,int required)
	{
		if (Float.isNaN(multiplier) || Float.isInfinite(multiplier)) multiplier = 1f;
		multiplier = Math.max(.25f, Math.min(4f, multiplier));
		return Math.max(1, Math.round((stem ? (progress < required / 2 ? 16 : 4) : 8) * multiplier * growthPercent(speedPercent) / 100f));
	}
	/** Progress and remainder packed as progress*divisor+remainder; one legacy step per divisor ticks. */
	public static long growDivided(int progress,int remainder,boolean stem,float multiplier,int speedPercent,int required,int divisor)
	{
		if(required<=0) return 0;
		divisor=Math.max(1,Math.min(1000,divisor));
		progress=Math.max(0,Math.min(required,progress));
		if(remainder<0 || remainder>=divisor || progress==required) remainder=0;
		int amount=step(progress,stem,multiplier,speedPercent,required);
		return Math.min((long)required*divisor,(long)progress*divisor+remainder+amount);
	}
	/** Limits match the cloche energy extraction and tank capacities. */
	public static int energyCost(int value) { return Math.max(1, Math.min(256, value)); }
	public static int fluidCost(int value) { return Math.max(1, Math.min(4000, value)); }
	/** GUI progress uses a signed short; never exceed 32767. */
	public static int doseDuration(int value) { return Math.max(1, Math.min(32767, value)); }
	public static int growthPercent(int value) { return Math.max(25, Math.min(400, value)); }
	/** Bounded composition of server-wide and crop-specific speed. */
	public static int combinedGrowthPercent(int global,int crop)
	{ return growthPercent((growthPercent(global)*growthPercent(crop)+50)/100); }
	/** Zero solid multiplier means no solid fertilizer; never apply its base modifier then. */
	public static float doseMultiplier(float liquid, float solid, int fluidPercent, int solidPercent)
	{
		if (Float.isNaN(liquid) || Float.isInfinite(liquid) || liquid<=0f) return 0f;
		float total=liquid * growthPercent(fluidPercent) / 100f;
		if (!Float.isNaN(solid) && !Float.isInfinite(solid) && solid>0f)
			total *= solid * growthPercent(solidPercent) / 100f;
		return Math.max(.25f,Math.min(4f,total));
	}
	public static boolean canFit(int existing, int add, int maximum)
	{
		return existing >= 0 && add > 0 && maximum > 0 && existing <= maximum && add <= maximum - existing;
	}
}
