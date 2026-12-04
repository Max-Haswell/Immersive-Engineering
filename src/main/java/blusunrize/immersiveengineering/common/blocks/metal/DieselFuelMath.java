package blusunrize.immersiveengineering.common.blocks.metal;

/** Arithmetic for registered diesel fuels, independent of Minecraft classes. */
public final class DieselFuelMath
{
	private DieselFuelMath() {}

	public static boolean isUsable(int burnTime)
	{
		return burnTime > 0;
	}

	public static int consumptionPerTick(int burnTime)
	{
		return isUsable(burnTime) ? 1000 / burnTime : 0;
	}
}
