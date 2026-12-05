import blusunrize.immersiveengineering.common.items.ShieldMagnetRules;
public final class ShieldMagnetRulesTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        boolean[] magnets = new boolean[36]; magnets[9] = true; magnets[32] = true;
        check(ShieldMagnetRules.destination(2, false, false, -1, magnets) == 9);
        check(ShieldMagnetRules.destination(2, true, true, 32, magnets) == 32);
        check(ShieldMagnetRules.destination(2, true, false, 32, magnets) == -1);
        check(ShieldMagnetRules.destination(2, true, true, -1, magnets) == -1);
        check(ShieldMagnetRules.destination(2, true, true, 2, magnets) == -1);
        check(ShieldMagnetRules.destination(2, true, true, 36, magnets) == -1);
        check(ShieldMagnetRules.destination(9, false, false, -1, magnets) == -1);
        check(ShieldMagnetRules.destination(2, false, false, -1, new boolean[35]) == -1);
        check(ShieldMagnetRules.destination(2, false, false, -1, null) == -1);
    }
}
