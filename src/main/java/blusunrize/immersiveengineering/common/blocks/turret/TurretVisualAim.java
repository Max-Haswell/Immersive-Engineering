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
    /**
     * Parameter along a ray from the base centre to just outside the machine.
     * For a linked vertical pair, a ray leaving through the top of the base
     * must also leave the upper cell. Callers still check entities along this
     * skipped section and block visibility for the remainder of the ray.
     */
    public static double projectileExit(double dx,double dy,double dz,boolean paired)
    {
        if(!finite(dx) || !finite(dy) || !finite(dz))return Double.NaN;
        double horizontal=Math.max(Math.abs(dx),Math.abs(dz));
        double max=Math.max(horizontal,Math.abs(dy));
        if(max<=0)return Double.NaN;
        if(!paired || dy<=0 || dy<=horizontal)return .501/max;
        double side=horizontal==0?Double.POSITIVE_INFINITY:.501/horizontal;
        return Math.min(1.501/dy,side);
    }
    /** Original five-tick action cycle, interpolated between client ticks. */
    public static float recoil(int ticks,float partial)
    {
        if(ticks<=0 || ticks>5)return 0;
        if(Float.isNaN(partial) || Float.isInfinite(partial))partial=0;
        partial=Math.max(0,Math.min(1,partial));
        float now=recoilStep(ticks),next=recoilStep(ticks-1);
        return now+(next-now)*partial;
    }
    private static float recoilStep(int ticks)
    {return ticks<=0?0:ticks>3?(5-ticks)/2f:ticks/3f;}
    public static float interpolate(float previous,float current,float partial)
    {
        if(Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0,Math.min(1,partial));
        previous=wrap(previous);
        return wrap(previous+wrap(wrap(current)-previous)*partial);
    }
}
