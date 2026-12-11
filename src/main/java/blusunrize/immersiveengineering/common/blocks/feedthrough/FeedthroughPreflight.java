/* Formation checks based on the IE 1.12.2 feedthrough by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.feedthrough;

/** Immutable-input preflight only. It does not transfer connections or modify the world. */
public final class FeedthroughPreflight
{
    private FeedthroughPreflight() {}
    /** Forge direction indices: down, up, north, south, west, east. */
    public static int opposite(int side) { return side>=0 && side<6 ? side^1 : -1; }
    /** Endpoints are positions supplied by a caller that has already read loaded chunks. */
    public static <T> boolean accepts(int facing,int otherFacing,Object firstType,Object secondType,
            boolean middleFullCube,boolean middleHasTile,boolean middleSupportedRender,
            T firstPosition,T secondPosition,T[] firstConnections,T[] secondConnections)
    {
        try { return acceptsChecked(facing,otherFacing,firstType,secondType,middleFullCube,middleHasTile,middleSupportedRender,
                firstPosition,secondPosition,firstConnections,secondConnections); }
        catch (RuntimeException failure) { return false; }
    }
    private static <T> boolean acceptsChecked(int facing,int otherFacing,Object firstType,Object secondType,
            boolean middleFullCube,boolean middleHasTile,boolean middleSupportedRender,
            T firstPosition,T secondPosition,T[] firstConnections,T[] secondConnections)
    {
        if (opposite(facing)<0 || otherFacing!=opposite(facing) || firstType==null || !firstType.equals(secondType)
                || !middleFullCube || middleHasTile || !middleSupportedRender
                || firstPosition==null || secondPosition==null || firstPosition.equals(secondPosition)
                || firstConnections==null || secondConnections==null || firstConnections.length>1 || secondConnections.length>1) return false;
        for (T a:firstConnections)
        {
            if (a==null || a.equals(firstPosition) || a.equals(secondPosition)) return false;
            for (T b:secondConnections) if (a.equals(b)) return false;
        }
        for (T b:secondConnections)
            if (b==null || b.equals(firstPosition) || b.equals(secondPosition)) return false;
        return true;
    }
}
