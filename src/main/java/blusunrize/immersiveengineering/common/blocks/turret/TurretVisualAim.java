package blusunrize.immersiveengineering.common.blocks.turret;

/** Visual yaw for a model whose muzzle points along negative Z. */
public final class TurretVisualAim
{
    private TurretVisualAim() {}
    public static float yaw(double dx, double dz)
    {
        if (Double.isNaN(dx) || Double.isInfinite(dx) || Double.isNaN(dz) || Double.isInfinite(dz)
                || (dx == 0 && dz == 0)) return 0;
        return (float)Math.toDegrees(Math.atan2(-dx, -dz));
    }
}
