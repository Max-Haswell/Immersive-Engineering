package blusunrize.immersiveengineering.common.blocks.turret;

/**
 * Read-only conservative bounds for ONE full-size gun/action pose. No reservation,
 * permissions, entity collision, continuous rotation or placement is implied.
 * The local bounds contain all moving OBJ vertices, including .3125 recoil.
 */
public final class TurretPoseClearance
{
    private TurretPoseClearance() {}
    private static boolean finite(double v){return !Double.isNaN(v) && !Double.isInfinite(v);}
    /** A detached world-local AABB; null for invalid angles. Rotation matches Y then X in the renderer. */
    public static double[] bounds(double yaw,double pitch)
    {
        if(!finite(yaw) || !finite(pitch))return null;
        double yr=Math.toRadians(yaw%360),pr=Math.toRadians(pitch%360);
        double cy=Math.cos(yr),sy=Math.sin(yr),cp=Math.cos(pr),sp=Math.sin(pr);
        double[] b={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,
                    Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY};
        for(double x:new double[]{-.08525,.75})for(double y:new double[]{.8125,1.9375})for(double z:new double[]{-.75,1.0})
        {
            double dx=x-.5,dy=y-1,dz=z-.5;
            double py=cp*dy-sp*dz,pz=sp*dy+cp*dz;
            double px=cy*dx+sy*pz; pz=-sy*dx+cy*pz;
            double[] v={px+.5,py+1,pz+.5};
            for(int i=0;i<3;i++){b[i]=Math.min(b[i],v[i]);b[i+3]=Math.max(b[i+3],v[i]);}
        }
        return b;
    }
    private static double shortest(double angle)
    { angle%=360; if(angle>=180)angle-=360; if(angle< -180)angle+=360; return angle; }
    /**
     * Conservative AABBs for a simultaneous shortest-path linear yaw/pitch sweep.
     * Each midpoint box is expanded by a Lipschitz bound for both rotations.
     * A rotating local AABB corner is <1.8 blocks from the pivot, including recoil.
     * These boxes do not reserve space or authorize placement or combat.
     */
    public static double[][] sweepBounds(double yaw0,double pitch0,double yaw1,double pitch1)
    {
        if(!finite(yaw0) || !finite(pitch0) || !finite(yaw1) || !finite(pitch1))return null;
        yaw0=shortest(yaw0);pitch0=shortest(pitch0);
        double dyaw=shortest(shortest(yaw1)-yaw0),dpitch=shortest(shortest(pitch1)-pitch0);
        int count=Math.max(1,(int)Math.ceil(Math.max(Math.abs(dyaw),Math.abs(dpitch))/10));
        double margin=1.8*Math.toRadians((Math.abs(dyaw)+Math.abs(dpitch))/(2*count))+1e-9;
        double[][] result=new double[count][];
        for(int i=0;i<count;i++)
        {
            double t=(i+.5)/count;
            double[] b=bounds(yaw0+dyaw*t,pitch0+dpitch*t);
            for(int axis=0;axis<3;axis++){b[axis]-=margin;b[axis+3]+=margin;}
            result[i]=b;
        }
        return result;
    }
    /** Check one static pose, excluding the two machine cells. */
    public static boolean clear(TurretMotionEnvelope.Space space,int x,int y,int z,int height,double yaw,double pitch)
    {
        double[] box=bounds(yaw,pitch);
        return box!=null && clearBoxes(space,x,y,z,height,new double[][]{box});
    }
    /** Read-only check of every swept box, repeating the entire snapshot. */
    public static boolean clearSweep(TurretMotionEnvelope.Space space,int x,int y,int z,int height,
                                     double yaw0,double pitch0,double yaw1,double pitch1)
    {
        double[][] boxes=sweepBounds(yaw0,pitch0,yaw1,pitch1);
        return boxes!=null && clearBoxes(space,x,y,z,height,boxes);
    }
    private static boolean clearBoxes(TurretMotionEnvelope.Space space,int x,int y,int z,int height,double[][] boxes)
    {
        if(space==null || height<=0 || y<0 || (long)y+1>=height)return false;
        try
        {
            for(int pass=0;pass<2;pass++)for(double[] b:boxes)
            {
                // Include borderline contact conservatively despite floating-point rotation.
                long x0=(long)Math.floor(x+b[0]-1e-7),x1=(long)Math.floor(x+b[3]+1e-7);
                long y0=(long)Math.floor(y+b[1]-1e-7),y1=(long)Math.floor(y+b[4]+1e-7);
                long z0=(long)Math.floor(z+b[2]-1e-7),z1=(long)Math.floor(z+b[5]+1e-7);
                if(x0<Integer.MIN_VALUE || x1>Integer.MAX_VALUE || z0<Integer.MIN_VALUE || z1>Integer.MAX_VALUE
                        || y0<0 || y1>=height || x1-x0>6 || y1-y0>6 || z1-z0>6)return false;
                for(long xx=x0;xx<=x1;xx++)for(long yy=y0;yy<=y1;yy++)for(long zz=z0;zz<=z1;zz++)
                {
                    if(xx==x && zz==z && (yy==y || yy==(long)y+1))continue;
                    if(!space.loaded((int)xx,(int)yy,(int)zz) || !space.empty((int)xx,(int)yy,(int)zz))return false;
                }
            }
            return true;
        }
        catch(RuntimeException invalid){return false;}
    }
}
