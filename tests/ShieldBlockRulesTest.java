import blusunrize.immersiveengineering.common.items.ShieldBlockRules;
public final class ShieldBlockRulesTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(ShieldBlockRules.facesAttack(0, 1, 0, 4));
        check(!ShieldBlockRules.facesAttack(0, 1, 0, -4));
        check(!ShieldBlockRules.facesAttack(0, 1, 4, 0));
        check(!ShieldBlockRules.facesAttack(0, 1, 0, 0));
        check(!ShieldBlockRules.facesAttack(Double.NaN, 1, 0, 1));
        check(ShieldBlockRules.durabilityCost(2.99f) == 0);
        check(ShieldBlockRules.durabilityCost(3f) == 4);
        check(ShieldBlockRules.durabilityCost(Float.POSITIVE_INFINITY) == 1025);
        check(ShieldBlockRules.durabilityCost(Float.NaN) == 0);
    }
}
