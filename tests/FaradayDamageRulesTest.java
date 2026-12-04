import blusunrize.immersiveengineering.common.items.FaradayDamageRules;

public class FaradayDamageRulesTest
{
	private static void check(boolean result) { if (!result) throw new AssertionError(); }
	public static void main(String[] args)
	{
		for (int pieces = 0; pieces < 16; pieces++)
		{
			check(FaradayDamageRules.blocks("flux", pieces) == (pieces == 15));
			check(!FaradayDamageRules.blocks("lightningBolt", pieces));
			check(!FaradayDamageRules.blocks("inFire", pieces));
			check(!FaradayDamageRules.blocks(null, pieces));
		}
	}
}
