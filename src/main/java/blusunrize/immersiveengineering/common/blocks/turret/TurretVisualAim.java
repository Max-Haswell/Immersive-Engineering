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
    /** Wrap angles for shortest-path interpolation across the -180/180 boundary. */
    public static float wrap(float angle)
    {
        if(Float.isNaN(angle) || Float.isInfinite(angle)) return 0;
        angle%=360f;
        if(angle>=180f) angle-=360f;
        if(angle< -180f) angle+=360f;
        return angle;
    }
    public static float step(float current,float target,boolean tracking)
    {
        current=wrap(current);target=wrap(target);
        float delta=wrap(target-current);
        float result=wrap(current+delta*(tracking?.5f:.25f));
        return !tracking && Math.abs(result)<.1f ? 0 : result;
    }
    public static float interpolate(float previous,float current,float partial)
    {
        if(Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0,Math.min(1,partial));
        previous=wrap(previous);
        return wrap(previous+wrap(wrap(current)-previous)*partial);
    }
}
