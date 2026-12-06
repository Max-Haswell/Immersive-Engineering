package blusunrize.immersiveengineering.common.blocks.metal;

/** Transient visual state; neither angle nor active status is saved in world data. */
public final class MixerVisualState
{
    private boolean active;
    private float angle;
    public boolean isActive() { return active; }
    public boolean setActive(boolean next) { if (active==next) return false; active=next; return true; }
    public void tick() { if (active) angle=(angle+9f)%360f; }
    public float angle(float partial)
    {
        if (Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0f,Math.min(1f,partial));
        return active ? (angle-(1f-partial)*9f+360f)%360f : angle;
    }
    public static boolean processing(MixerProcess.Result result)
    { return result==MixerProcess.Result.PROGRESSED || result==MixerProcess.Result.COMPLETED; }
}
