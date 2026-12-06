package blusunrize.immersiveengineering.common.blocks.turret;

/** Geometry shared by future turret variants. This class does not authorize or attack entities. */
public final class TurretTargetRules
{
    private TurretTargetRules() {}

    /** Reject invalid coordinates, targets closer than one block and those outside a spherical range. */
    public static boolean inRange(double originX,double originY,double originZ,
            double targetX,double targetY,double targetZ,double range)
    {
        if (!finite(originX) || !finite(originY) || !finite(originZ) || !finite(targetX)
                || !finite(targetY) || !finite(targetZ) || !finite(range) || range<=0 || range>64) return false;
        double x=targetX-originX,y=targetY-originY,z=targetZ-originZ;
        // Checking each component first prevents overflow in the squared distance.
        if (!finite(x) || !finite(y) || !finite(z) || Math.abs(x)>range || Math.abs(y)>range || Math.abs(z)>range) return false;
        double distance=x*x+y*y+z*z;
        return distance>=1 && distance<=range*range;
    }
    private static boolean finite(double v) { return !Double.isNaN(v) && !Double.isInfinite(v); }
}
