package blusunrize.immersiveengineering.client.render;

import java.util.ArrayList;
import java.util.List;

/** Geometry of horizontal fluid surfaces in the 1.7.10 mixer model. */
public final class MixerFluidSurface
{
    public static final class Layer
    {
        public final int index;
        public final double y, halfWidth;
        private Layer(int index,double y,double halfWidth){this.index=index;this.y=y;this.halfWidth=halfWidth;}
    }
    private MixerFluidSurface() {}
    /** Amounts are in bottom-to-top insertion order. Invalid volumes are skipped and capacity is a hard limit. */
    public static List<Layer> layout(int[] amounts,int capacity)
    {
        List<Layer> result=new ArrayList<Layer>();
        if(amounts==null || capacity<=0) return result;
        long sum=0;
        for(int i=0;i<amounts.length && sum<capacity;i++)
        {
            if(amounts[i]<=0) continue;
            sum=Math.min((long)capacity,sum+(long)amounts[i]);
            double height=1.125*sum/capacity;
            // The lower part of the vessel narrows, as in the 1.12 model.
            double halfWidth=Math.min(.8125,.5+height*2.5);
            result.add(new Layer(i,-.125+height,halfWidth));
        }
        return result;
    }
}
