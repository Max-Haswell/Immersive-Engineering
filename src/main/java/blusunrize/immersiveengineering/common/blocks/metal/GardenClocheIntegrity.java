package blusunrize.immersiveengineering.common.blocks.metal;

/** Read-only structural check; the caller must not load unloaded chunks in its probe. */
public final class GardenClocheIntegrity
{
	public interface PartProbe { boolean isPart(int verticalOffset, int metadata); }
	private GardenClocheIntegrity() {}
	public static boolean isIntact(int baseMeta, int y, int worldHeight, PartProbe probe)
	{
		if (probe == null || y < 0 || y >= worldHeight) return false;
		if (baseMeta == 0) return probe.isPart(0, 0);
		if (baseMeta != 3 || y > worldHeight-3) return false;
		return probe.isPart(0, 3) && probe.isPart(1, 1) && probe.isPart(2, 2);
	}
}
