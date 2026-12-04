import blusunrize.immersiveengineering.common.blocks.metal.DieselFuelMath;

public class DieselFuelMathTest
{
	private static void check(boolean condition)
	{
		if (!condition) throw new AssertionError();
	}

	public static void main(String[] args)
	{
		check(!DieselFuelMath.isUsable(0));
		check(!DieselFuelMath.isUsable(-1));
		check(!DieselFuelMath.isUsable(Integer.MIN_VALUE));
		check(DieselFuelMath.consumptionPerTick(0) == 0);
		check(DieselFuelMath.consumptionPerTick(-1) == 0);
		check(DieselFuelMath.consumptionPerTick(125) == 8);
		check(DieselFuelMath.consumptionPerTick(175) == 5);
		check(DieselFuelMath.consumptionPerTick(375) == 2);
		// Existing behaviour for long burn times is deliberately unchanged.
		check(DieselFuelMath.isUsable(1001));
		check(DieselFuelMath.consumptionPerTick(1001) == 0);
	}
}
