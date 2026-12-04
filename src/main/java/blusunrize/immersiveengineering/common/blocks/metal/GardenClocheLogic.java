package blusunrize.immersiveengineering.common.blocks.metal;

/** Arithmetic shared by the cloche and its regression tests. */
public final class GardenClocheLogic
{
	private GardenClocheLogic() {}
	public static int advance(int progress, boolean fertilized, int required)
	{
		if (required <= 0) return 0;
		return Math.min(required, Math.max(0, progress) + (fertilized ? 2 : 1));
	}
	public static boolean canFit(int existing, int add, int maximum)
	{
		return existing >= 0 && add > 0 && maximum > 0 && existing <= maximum && add <= maximum - existing;
	}
}
