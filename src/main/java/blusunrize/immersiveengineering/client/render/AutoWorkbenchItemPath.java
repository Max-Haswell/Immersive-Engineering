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

    /** Grouped representatives enter in pairs as in the original renderer.
     * A bounded four-column layout remains for unusually large recipes.
     * The returned coordinates are detached and never influence processing. */
    public static float[] position(float t,boolean mirrored,int index,int count)
    {
        if(count<1 || count>16 || index<0 || index>=count) return null;
        float[] p=position(t,false);
        if(p==null) return null;
        if(count>1 && count<=6)
        {
            int lines=(count+1)/2,row=index/2;
            float ox=(count>2?-.3125f:0)+(lines-row)*.0625f+(index%2)*.3125f;
            float oz=-(lines-1)*.234375f/2f+row*.234375f;
            p[0]+=ox;p[2]+=oz;
            float sub=t-row*4;
            if(sub<=24)
            {
                p[3]=67.5f;
                if(sub<=19)
                {
                    p[2]=-.5f+.25f+(19-sub)/10f*.5f;
                    p[1]=.15625f+.25f+(19-sub)/10f*.21875f;
                }
                else
                {
                    // Join the slide to the normal grouped path without the
                    // quarter-block jump at 19 or the origin mismatch at 24.
                    float blend=(sub-19)/5f;
                    p[2]=-.25f+blend*(-.1875f+oz);
                    p[1]=.15625f+(1-blend)*.25f;
                }
            }
        }
        else if(count>1)
        {
            p[0]+=((index%4)-1.5f)*.105f;p[2]+=(index/4)*.105f;
        }
        if(mirrored)p[0]=1-p[0];
        return p;
    }
}
