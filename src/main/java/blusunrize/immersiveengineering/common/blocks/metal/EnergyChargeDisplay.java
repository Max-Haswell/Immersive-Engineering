package blusunrize.immersiveengineering.common.blocks.metal;

/** Display-only normalization of potentially invalid third-party item readings. */
public final class EnergyChargeDisplay
{
    private EnergyChargeDisplay() {}
    public static float fraction(double stored, double maximum)
    {
        if(Double.isNaN(stored) || Double.isInfinite(stored) || Double.isNaN(maximum)
                || Double.isInfinite(maximum) || maximum<=0 || stored<=0) return 0;
        return (float)Math.min(1,stored/maximum);
    }
    public static int decile(double stored,double maximum) { return (int)(10*fraction(stored,maximum)); }
    public static int comparator(double stored,double maximum) { return (int)(15*fraction(stored,maximum)); }
}
