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
		return Math.min(required, Math.max(0, progress) + (fertilized ? 2 : 1));
	}
	public static int grow(int progress, boolean stem, boolean fertilized, int required)
	{
		if (required <= 0) return 0;
		int amount = stem ? (progress < required / 2 ? 16 : 4) : 8;
		if (fertilized) amount = amount * 5 / 4;
		return Math.min(required, Math.max(0, progress) + amount);
	}
	public static boolean canFit(int existing, int add, int maximum)
	{
		return existing >= 0 && add > 0 && maximum > 0 && existing <= maximum && add <= maximum - existing;
	}
}
