package blusunrize.immersiveengineering.common.util.compat;

/** Overflow-safe RF/EU conversions; a nonpositive rate disables conversion. */
public final class EnergyConversionMath
{
    private EnergyConversionMath() {}
    public static double rfToEu(int rf, int ratio)
    {
        return rf>0 && ratio>0 ? rf/(double)ratio : 0;
    }
    /** Round down so a fractional EU offer never yields more RF than it pays for. */
    public static int euToRf(double eu, int ratio)
    {
        if(ratio<=0 || Double.isNaN(eu) || Double.isInfinite(eu) || eu<=0) return 0;
        double product=eu*ratio;
        int result=(int)Math.min(Integer.MAX_VALUE,Math.floor(product));
        while(result>0 && result/(double)ratio>eu) result--;
        return result;
    }
}
