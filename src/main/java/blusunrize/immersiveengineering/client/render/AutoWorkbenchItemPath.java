package blusunrize.immersiveengineering.client.render;

/** Display-only single-item path, adapted from the 1.12.2 180-tick workbench animation. */
public final class AutoWorkbenchItemPath
{
    private AutoWorkbenchItemPath() {}
    /** Local model coordinates and rotation about X; null means no item should be rendered. */
    public static float[] position(float t, boolean mirrored)
    {
        if (Float.isNaN(t) || Float.isInfinite(t) || t<=9 || t>=180) return null;
        float x=-.5f,y=.15625f,z=-.4375f,angle=90;
        if (t<=24)
        {
            angle=67.5f;
            if (t<=19) { z+=.25f+(19-t)/10f*.5f; y+=.25f+(19-t)/10f*.21875f; }
            else { z+=(24-t)/5f*.25f; y+=(24-t)/5f*.25f; }
        }
        else if (t<=40) x+=(t-24)/16f;
        else if (t<=100)
        {
            x+=1;
            y+=Math.max(0,blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchVisualState.lift(t)-.0625f);
        }
        else if (t<=116) { x+=1; z+=(t-100)/16f; }
        else if (t<=132) { x+=1+(t-116)/16f; z+=1; }
        else if (t<=172)
        {
            x+=2; z+=1;
            y+=blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchVisualState.press(t)*.0625f;
        }
        else { x+=2+(t-172)/16f; z+=1; }
        return new float[]{mirrored ? 1-x : x,y,z,angle};
    }
}
