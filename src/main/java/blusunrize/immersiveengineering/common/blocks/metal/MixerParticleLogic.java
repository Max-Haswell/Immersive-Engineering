package blusunrize.immersiveengineering.common.blocks.metal;

/** Client-only visual coordinates, in world offsets from a mixer master. */
public final class MixerParticleLogic
{
    private MixerParticleLogic() {}
    /** Null means no particle; radiusFraction is bounded to the visible fluid surface. */
    public static double[] position(boolean active,int amount,int capacity,float angle,float radiusFraction)
    {
        if (!active || amount<=0 || capacity<=0 || Float.isNaN(angle) || Float.isInfinite(angle)
                || Float.isNaN(radiusFraction) || Float.isInfinite(radiusFraction)) return null;
        double height=1.125*Math.min((long)amount,(long)capacity)/capacity;
        double radius=Math.min(.8125,.5+height*2.5)*Math.max(0,Math.min(1,radiusFraction));
        double a=Math.toRadians(angle);
        return new double[]{.5+Math.cos(a)*radius,-.125+height+.02,.5+Math.sin(a)*radius};
    }
}
