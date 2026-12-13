package blusunrize.immersiveengineering.common.blocks.turret;

/**
 * Conservative clearance for the original gun/action mesh with arbitrary yaw and
 * pitch about (.5,1,.5), including up to .3125 blocks of recoil translation.
 * This is not a world reservation.
 * Callers must check again before use and must not silently load missing chunks.
 */
public final class TurretMotionEnvelope
{
    public static final double PIVOT_X=.5, PIVOT_Y=1, PIVOT_Z=.5, MODEL_RADIUS=1.34, MAX_RECOIL=.3125, RADIUS=MODEL_RADIUS+MAX_RECOIL;
    private TurretMotionEnvelope() {}
    public interface Space
    {
        boolean loaded(int x,int y,int z);
        /** Must mean actual air, not replaceable or merely non-solid. */
        boolean empty(int x,int y,int z);
    }
    private static double axisDistance(double center,int lower)
    {return center<lower?lower-center:center>lower+1?center-(lower+1):0;}
    /** Includes every voxel touched by the bounding sphere; excludes the two machine cells. */
    public static boolean contains(int dx,int dy,int dz)
    {
        if(dx< -2 || dx>2 || dy< -1 || dy>2 || dz< -2 || dz>2)return false;
        if(dx==0 && dz==0 && (dy==0 || dy==1))return false;
        double x=axisDistance(PIVOT_X,dx),y=axisDistance(PIVOT_Y,dy),z=axisDistance(PIVOT_Z,dz);
        return x*x+y*y+z*z<=RADIUS*RADIUS;
    }
    /** Returns false on out-of-world, unloaded, occupied, or failed reads. Never modifies the world. */
    public static boolean clear(Space space,int x,int y,int z,int height)
    {
        if(space==null || height<=0 || y<0 || y>=height || (long)y+1>=height
                || (long)x-2<Integer.MIN_VALUE || (long)x+2>Integer.MAX_VALUE
                || (long)z-2<Integer.MIN_VALUE || (long)z+2>Integer.MAX_VALUE)return false;
        try
        {
            // Repeat the whole snapshot: callbacks may change previously examined cells.
            for(int pass=0;pass<2;pass++)for(int dy=-1;dy<=2;dy++)for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)
            {
                if(!contains(dx,dy,dz))continue;
                long yy=(long)y+dy;if(yy<0 || yy>=height)return false;
                int px=x+dx,py=(int)yy,pz=z+dz;
                if(!space.loaded(px,py,pz) || !space.empty(px,py,pz))return false;
            }
            return true;
        }
        catch(RuntimeException failure){return false;}
    }
}
