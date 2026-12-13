package blusunrize.immersiveengineering.client.render;

/** Axis-angle rotation of the upright model about the centre of its base block. */
public final class TeslaModelRotation
{
    private TeslaModelRotation() {}
    /** Returns angle, x, y, z; null for an invalid Forge direction. */
    public static float[] forFacing(int facing)
    {
        switch(facing)
        {
            case 0:return new float[]{180,1,0,0};
            case 1:return new float[]{0,1,0,0};
            case 2:return new float[]{-90,1,0,0};
            case 3:return new float[]{90,1,0,0};
            case 4:return new float[]{90,0,0,1};
            case 5:return new float[]{-90,0,0,1};
            default:return null;
        }
    }
}
