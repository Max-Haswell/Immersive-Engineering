package blusunrize.immersiveengineering.common.blocks.metal;

/**
 * Geometry only for future full-size 1.12-style turrets and Tesla coils.
 * Direction indices follow ForgeDirection: DOWN, UP, NORTH, SOUTH, WEST, EAST.
 * No world access, chunk loading, authorization, block writes, or rendering occurs here.
 */
public final class TwoBlockMachineLayout
{
    public static final int DOWN=0, UP=1, NORTH=2, SOUTH=3, WEST=4, EAST=5;
    private static final int[] DX={0,0,0,0,-1,1}, DY={-1,1,0,0,0,0}, DZ={0,0,-1,1,0,0};
    public static final class Position
    {
        public final int x,y,z;
        private Position(int x,int y,int z){this.x=x;this.y=y;this.z=z;}
    }
    private final Position base,dummy;
    private final int facing;
    private final boolean turret;
    private TwoBlockMachineLayout(Position base,Position dummy,int facing,boolean turret)
    {this.base=base;this.dummy=dummy;this.facing=facing;this.turret=turret;}
    public Position base(){return base;}
    public Position dummy(){return dummy;}
    public int facing(){return facing;}
    private static boolean validDirection(int direction){return direction>=DOWN && direction<=EAST;}
    private static Position shift(int x,int y,int z,int direction,int multiplier,int height)
    {
        if(!validDirection(direction) || height<=0 || y<0 || y>=height)return null;
        long px=(long)x+multiplier*DX[direction], py=(long)y+multiplier*DY[direction], pz=(long)z+multiplier*DZ[direction];
        if(px<Integer.MIN_VALUE || px>Integer.MAX_VALUE || pz<Integer.MIN_VALUE || pz>Integer.MAX_VALUE || py<0 || py>=height)return null;
        return new Position((int)px,(int)py,(int)pz);
    }
    /** Tesla's second block extends in its facing direction. */
    public static TwoBlockMachineLayout tesla(int x,int y,int z,int facing,int worldHeight)
    {
        Position dummy=shift(x,y,z,facing,1,worldHeight);
        return dummy==null?null:new TwoBlockMachineLayout(new Position(x,y,z),dummy,facing,false);
    }
    /** Turret faces horizontally, but its second block is always above the base. */
    public static TwoBlockMachineLayout turret(int x,int y,int z,int facing,int worldHeight)
    {
        if(facing<NORTH || facing>EAST)return null;
        Position dummy=shift(x,y,z,UP,1,worldHeight);
        return dummy==null?null:new TwoBlockMachineLayout(new Position(x,y,z),dummy,facing,true);
    }
    /** Resolve the base from the second part; never guess for an invalid orientation. */
    public static Position baseFromDummy(int x,int y,int z,int facing,boolean turret,int worldHeight)
    {
        if(turret && (facing<NORTH || facing>EAST))return null;
        return shift(x,y,z,turret?UP:facing,-1,worldHeight);
    }
    /** Original local selection/collision bounds of the second block, returned as a fresh array. */
    public float[] dummyBounds()
    {
        if(turret)
        {
            switch(facing)
            {
                case NORTH:return new float[]{.125f,.0625f,.125f,.875f,.875f,1};
                case SOUTH:return new float[]{.125f,.0625f,0,.875f,.875f,.875f};
                case WEST:return new float[]{.125f,.0625f,.125f,1,.875f,.875f};
                case EAST:return new float[]{0,.0625f,.125f,.875f,.875f,.875f};
                default:throw new IllegalStateException("Invalid turret direction");
            }
        }
        switch(facing)
        {
            case DOWN:return new float[]{.125f,.125f,.125f,.875f,1,.875f};
            case UP:return new float[]{.125f,0,.125f,.875f,.875f,.875f};
            case NORTH:return new float[]{.125f,.125f,.125f,.875f,.875f,1};
            case SOUTH:return new float[]{.125f,.125f,0,.875f,.875f,.875f};
            case WEST:return new float[]{.125f,.125f,.125f,1,.875f,.875f};
            case EAST:return new float[]{0,.125f,.125f,.875f,.875f,.875f};
            default:throw new IllegalStateException("Invalid Tesla direction");
        }
    }
    /**
     * Rotate an upright full-size Tesla model point about the base block centre.
     * This is geometry only, not a rendering transform or a collision check.
     */
    public double[] teslaPointFromUpright(double x,double y,double z)
    {
        if(turret)throw new IllegalStateException("A turret is not a Tesla coil");
        if(Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)
                || Double.isInfinite(x) || Double.isInfinite(y) || Double.isInfinite(z))return null;
        switch(facing)
        {
            case DOWN:return new double[]{x,1-y,1-z};
            case UP:return new double[]{x,y,z};
            case NORTH:return new double[]{x,z,1-y};
            case SOUTH:return new double[]{x,1-z,y};
            case WEST:return new double[]{1-y,x,z};
            case EAST:return new double[]{y,1-x,z};
            default:throw new IllegalStateException("Invalid Tesla direction");
        }
    }
    /** Approximate center of the Tesla discharge ring, relative to the base block. */
    public double[] teslaArcOrigin()
    {
        if(turret)throw new IllegalStateException("A turret is not a Tesla coil");
        return teslaPointFromUpright(.5,1.625,.5);
    }
}
