/* Curing thresholds adapted from Immersive Engineering 1.12.2, BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.concrete;

/** Pure curing rules. The world, persistence and protected fluid flow are not implemented here. */
public final class ConcreteCuring
{
    public enum Shape { SHEET, QUARTER, HALF, THREE_QUARTER, FULL }
    private ConcreteCuring() {}

    /** Level and age are independent 0..15 values; metadata alone cannot store both in 1.7.10. */
    private static void validate(int level, int age)
    {
        if(level<0 || level>15 || age<0 || age>15) throw new IllegalArgumentException("Concrete level and age must be in 0..15");
    }
    public static boolean isReady(int level, int age)
    {
        validate(level,age);
        return age>=Math.min(14,16-level);
    }
    public static int nextAge(int level, int age)
    {
        validate(level,age);
        return Math.min(15,age+1);
    }
    /** The caller must first establish that curing is permitted and the fluid is ready. */
    public static Shape shape(int level)
    {
        validate(level,0);
        if(level>=14) return Shape.SHEET;
        if(level>=10) return Shape.QUARTER;
        if(level>=6) return Shape.HALF;
        if(level>=2) return Shape.THREE_QUARTER;
        return Shape.FULL;
    }
}
