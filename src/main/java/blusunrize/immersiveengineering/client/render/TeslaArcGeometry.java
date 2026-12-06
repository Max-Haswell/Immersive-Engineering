package blusunrize.immersiveengineering.client.render;

/** Deterministic short-lived visual only; coordinates are relative to the tile. */
public final class TeslaArcGeometry
{
    private TeslaArcGeometry() {}
    public static double[][] points(double dx,double dy,double dz,int seed)
    {
        if (Double.isNaN(dx) || Double.isNaN(dy) || Double.isNaN(dz)
                || Double.isInfinite(dx) || Double.isInfinite(dy) || Double.isInfinite(dz)
                || Math.abs(dx)>10 || Math.abs(dy)>10 || Math.abs(dz)>10) return new double[0][0];
        double[][] result=new double[13][3];
        for (int i=0;i<result.length;i++)
        {
            double t=i/12.0;
            double jitter=(i==0 || i==12) ? 0 : Math.sin((seed*0.173+i*12.9898))*0.12;
            result[i][0]=.5+dx*t+jitter;
            result[i][1]=.85+(dy-.35)*t+jitter*.6;
            result[i][2]=.5+dz*t-jitter;
        }
        return result;
    }
}
