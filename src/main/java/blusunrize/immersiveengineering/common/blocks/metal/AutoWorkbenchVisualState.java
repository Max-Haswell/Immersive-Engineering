package blusunrize.immersiveengineering.common.blocks.metal;

/** Transient visual timing for the sequential 180-tick workbench; no crafting state. */
public final class AutoWorkbenchVisualState
{
    private boolean active;
    private int progress;
    public boolean isActive() { return active; }
    public int getProgress() { return progress; }
    private static int clamp(int value) { return Math.max(0,Math.min(179,value)); }

    /** Server: signal start, stop, or a discontinuity; ordinary advancement needs no packet. */
    public boolean updateServer(boolean nextActive,int nextProgress)
    {
        nextProgress=clamp(nextProgress);
        boolean changed=active!=nextActive || (nextActive && progress+1!=nextProgress)
                || (!nextActive && progress!=nextProgress);
        active=nextActive; progress=nextProgress; return changed;
    }
    /** Client packet or chunk load; visual state never restores paid process progress. */
    public void receive(boolean nextActive,int nextProgress) { active=nextActive; progress=clamp(nextProgress); }
    public void tickClient() { if (active && progress<179) progress++; }
    public float frame(float partial)
    {
        if (Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0,Math.min(1,partial));
        return active ? Math.min(179,progress+partial) : progress;
    }
    /** Curves adapted from IE 1.12.2, scaled to this port's single 180-tick process. */
    public static float lift(float t)
    {
        if (Float.isNaN(t) || t<=40 || t>=100) return 0;
        if (t<=60) return (t-40)/20f*.3125f;
        if (t<=80) return .3125f;
        return (100-t)/20f*.3125f;
    }
    public static float drill(float t)
    {
        if (Float.isNaN(t) || t<=40 || t>=100) return 0;
        float step=t<=60 ? 4+(60-t)*4 : t<=80 ? 4 : 4+(t-80)*4;
        return t%step/step*360;
    }
    public static float press(float t)
    {
        if (Float.isNaN(t) || t<=132 || t>=172) return 0;
        if (t<=142) return (t-132)/10f;
        if (t<=162) return 1;
        return (172-t)/10f;
    }
}
