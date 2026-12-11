package blusunrize.immersiveengineering.client.render;

/** Bounded visual-only coordinates in local belljar space. */
public final class GardenClocheRenderGeometry {
    private GardenClocheRenderGeometry() {}
    private static float clamp(float growth) { return Float.isNaN(growth)?0:Math.max(0,Math.min(1,growth)); }
    /** x0, y0, z0, x1, y1, z1 for a compact bush, never outside the glass. */
    public static double[] bush(float growth) {
        double g=clamp(growth), half=.13+.19*g;
        return new double[]{.5-half,1.065,.5-half,.5+half,1.065+.38+.40*g,.5+half};
    }
    /** Cross-plane bottom and height, growing down from the roof. */
    public static double[] hanging(float growth) {
        double height=.20+.90*clamp(growth), top=2.42;
        return new double[]{top-height,height};
    }
    /** Horizontal span of thin stacked stems. */
    public static double[] thinSpan() { return new double[]{.43,.57}; }
}
