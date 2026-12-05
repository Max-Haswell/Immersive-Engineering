package blusunrize.immersiveengineering.common.items;

/** Small, bounded button protocol for the workbench's vanilla container packet. */
public final class FluorescentTubeColor
{
	public static final int FIRST_BUTTON = 100;
	private FluorescentTubeColor() {}
	/** Six directions, with a second set for a step of 16. Returns -1 for invalid button IDs. */
	public static int adjust(int rgb, int button)
	{
		int action = button - FIRST_BUTTON;
		if (action < 0 || action >= 12) return -1;
		int step = action >= 6 ? 16 : 1;
		action %= 6;
		int shift = 16 - (action / 2) * 8;
		int value = (rgb >> shift) & 255;
		value = Math.max(0, Math.min(255, value + (action % 2 == 0 ? -step : step)));
		return (rgb & 0xffffff & ~(255 << shift)) | (value << shift);
	}
}
