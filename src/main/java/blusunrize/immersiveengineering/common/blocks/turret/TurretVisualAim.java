package blusunrize.immersiveengineering.common.blocks.turret;

/** Visual angles for a model whose muzzle points along negative Z. */
public final class TurretVisualAim
{
    private TurretVisualAim() {}
    private static boolean finite(double value) { return !Double.isNaN(value) && !Double.isInfinite(value); }
    public static float pitch(double dx, double dy, double dz)
    {
        if (!finite(dx) || !finite(dy) || !finite(dz)) return 0;
        return (float)Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
    }
    public static float yaw(double dx, double dz)
    {
        if (!finite(dx) || !finite(dz)
                || (dx == 0 && dz == 0)) return 0;
        return (float)Math.toDegrees(Math.atan2(-dx, -dz));
    }
}
