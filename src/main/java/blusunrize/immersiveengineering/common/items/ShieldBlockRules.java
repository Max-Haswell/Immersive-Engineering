package blusunrize.immersiveengineering.common.items;

/** Horizontal front hemisphere test, independent of vertical look angle. */
public final class ShieldBlockRules
{
	private ShieldBlockRules() {}
	public static boolean facesAttack(double lookX, double lookZ, double attackX, double attackZ)
	{
		if (Double.isNaN(lookX) || Double.isNaN(lookZ) || Double.isNaN(attackX) || Double.isNaN(attackZ)
				|| Double.isInfinite(lookX) || Double.isInfinite(lookZ) || Double.isInfinite(attackX) || Double.isInfinite(attackZ)) return false;
		return lookX * attackX + lookZ * attackZ > 0;
	}
	public static int durabilityCost(float damage)
	{
		if (Float.isNaN(damage) || damage < 3) return 0;
		return 1 + (int)Math.min(1024, damage);
	}
}
