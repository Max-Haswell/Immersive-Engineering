package blusunrize.immersiveengineering.common.items;

/** Rules for the types of electrical damage available in this 1.7.10 port. */
public final class FaradayDamageRules
{
	private FaradayDamageRules() {}

	public static boolean blocks(String damageType, int pieces)
	{
		return "flux".equals(damageType) && pieces == 15;
	}
}
