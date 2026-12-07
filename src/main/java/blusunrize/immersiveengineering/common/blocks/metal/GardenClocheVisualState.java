package blusunrize.immersiveengineering.common.blocks.metal;

/** Ephemeral client prediction. It never controls harvest, power or saved progress. */
public final class GardenClocheVisualState
{
    private boolean active, stem;
    private int clientTicks, speedPercent=100, divisor=1;
    private long scaledProgress;
    private float multiplier=1f;
    public boolean updateServer(boolean running, int actual, boolean isStem, float rate)
    { return updateServer(running,actual,isStem,rate,100); }
    public boolean updateServer(boolean running, int actual, boolean isStem, float rate,int speed)
    { return updateServer(running,actual,isStem,rate,speed,1,0); }
    public boolean updateServer(boolean running,int actual,boolean isStem,float rate,int speed,int newDivisor,int remainder)
    {
        rate=normalize(rate); speed=GardenClocheLogic.growthPercent(speed);
        newDivisor=Math.max(1,Math.min(1000,newDivisor));
        boolean changed=active!=running || stem!=isStem || Float.compare(multiplier,rate)!=0 || speedPercent!=speed || divisor!=newDivisor;
        active=running; stem=isStem; multiplier=rate; speedPercent=speed; divisor=newDivisor;
        int clamped=clamp(actual);
        if(remainder<0 || remainder>=divisor || clamped==TileEntityGardenCloche.MAX_PROGRESS) remainder=0;
        scaledProgress=(long)clamped*divisor+remainder;
        return changed;
    }
    public void read(boolean running, int actual, boolean isStem, float rate)
    { read(running,actual,isStem,rate,100); }
    public void read(boolean running, int actual, boolean isStem, float rate,int speed)
    { read(running,actual,isStem,rate,speed,1,0); }
    public void read(boolean running,int actual,boolean isStem,float rate,int speed,int newDivisor,int remainder)
    { updateServer(running,actual,isStem,rate,speed,newDivisor,remainder); clientTicks=0; }
    private long next()
    { return GardenClocheLogic.growDivided((int)(scaledProgress/divisor),(int)(scaledProgress%divisor),stem,multiplier,speedPercent,TileEntityGardenCloche.MAX_PROGRESS,divisor); }
    public void tickClient()
    {
        if(active && ++clientTicks>60) active=false;
        if(active) scaledProgress=next();
    }
    public float frame(float partial)
    {
        if(Float.isNaN(partial) || Float.isInfinite(partial)) partial=0;
        partial=Math.max(0f,Math.min(1f,partial));
        double value=scaledProgress;
        if(active) value+=(next()-scaledProgress)*partial;
        return (float)Math.min(TileEntityGardenCloche.MAX_PROGRESS,value/divisor);
    }
    public boolean isActive() { return active; }
    public boolean isStem() { return stem; }
    public float getMultiplier() { return multiplier; }
    public int getSpeedPercent() { return speedPercent; }
    public int getDivisor() { return divisor; }
    private static int clamp(int value) { return Math.max(0,Math.min(TileEntityGardenCloche.MAX_PROGRESS,value)); }
    private static float normalize(float value)
    { return Float.isNaN(value) || Float.isInfinite(value) ? 1f : Math.max(.25f,Math.min(4f,value)); }
}
