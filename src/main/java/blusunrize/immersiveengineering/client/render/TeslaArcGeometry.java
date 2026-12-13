package blusunrize.immersiveengineering.client.render;

/** Deterministic short-lived visual only; coordinates are relative to the tile. */
public final class TeslaArcGeometry
{
    private TeslaArcGeometry() {}
    /** Existing one-block arc, with target displacement measured from the block centre. */
    public static double[][] points(double dx,double dy,double dz,int seed)
    {
        return pointsFrom(.5,.85,.5,dx,dy,dz,seed);
    }
    /**
     * Arc from an explicit tile-relative origin to a target displacement from the
     * base-block centre. The full-size machine may place its ring in a second cell.
     */
    public static double[][] pointsFrom(double ox,double oy,double oz,double dx,double dy,double dz,int seed)
    {
        if (!finite(ox) || !finite(oy) || !finite(oz) || !finite(dx) || !finite(dy) || !finite(dz)
                || Math.abs(ox)>2 || Math.abs(oy)>2 || Math.abs(oz)>2
                || Math.abs(dx)>10 || Math.abs(dy)>10 || Math.abs(dz)>10) return new double[0][0];
        double[][] result=new double[13][3];
        for (int i=0;i<result.length;i++)
        {
            double t=i/12.0;
            double jitter=(i==0 || i==12) ? 0 : Math.sin((seed*0.173+i*12.9898))*0.12;
            result[i][0]=ox+(.5+dx-ox)*t+jitter;
            result[i][1]=oy+(.5+dy-oy)*t+jitter*.6;
            result[i][2]=oz+(.5+dz-oz)*t-jitter;
        }
        return result;
    }
    private static boolean finite(double value){return !Double.isNaN(value) && !Double.isInfinite(value);}
}
