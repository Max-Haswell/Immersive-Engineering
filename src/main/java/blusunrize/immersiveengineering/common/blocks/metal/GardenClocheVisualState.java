package blusunrize.immersiveengineering.common.blocks.metal;

/** Ephemeral client prediction. It never controls harvest, power or saved progress. */
public final class GardenClocheVisualState
{
    private boolean active, stem;
    private int clientTicks;
    private float progress, multiplier=1f;
    public boolean updateServer(boolean running, int actual, boolean isStem, float rate)
    {
        rate=normalize(rate);
        boolean changed=active!=running || stem!=isStem || Float.compare(multiplier,rate)!=0;
        active=running; stem=isStem; multiplier=rate; progress=clamp(actual);
        return changed;
    }
    public void read(boolean running, int actual, boolean isStem, float rate)
    { updateServer(running,actual,isStem,rate); clientTicks=0; }
    public void tickClient()
    {
        if(active && ++clientTicks>60) active=false;
        if(active) progress=GardenClocheLogic.grow((int)progress,stem,multiplier,TileEntityGardenCloche.MAX_PROGRESS);
    }
    public float frame(float partial)
    {
        if(!active) return progress;
        if(Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0f,Math.min(1f,partial));
        int next=GardenClocheLogic.grow((int)progress,stem,multiplier,TileEntityGardenCloche.MAX_PROGRESS);
        return Math.min(TileEntityGardenCloche.MAX_PROGRESS,progress+(next-progress)*partial);
    }
    public boolean isActive() { return active; }
    public boolean isStem() { return stem; }
    public float getMultiplier() { return multiplier; }
    private static int clamp(int value) { return Math.max(0,Math.min(TileEntityGardenCloche.MAX_PROGRESS,value)); }
    private static float normalize(float value)
    { return Float.isNaN(value) || Float.isInfinite(value) ? 1f : Math.max(1f,Math.min(4f,value)); }
}
