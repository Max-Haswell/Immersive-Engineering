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
        double vx=.5+dx-ox,vy=.5+dy-oy,vz=.5+dz-oz;
        double length=Math.sqrt(vx*vx+vy*vy+vz*vz);
        // Two perpendicular axes prevent a bolt parallel to the old fixed jitter
        // vector from collapsing into an almost straight line.
        double ux=1,uy=0,uz=0,wx=0,wy=0,wz=1;
        if(length>1e-9)
        {
            vx/=length;vy/=length;vz/=length;
            double ax=Math.abs(vy)<.9?0:1,ay=Math.abs(vy)<.9?1:0;
            ux=vy*0-vz*ay;uy=vz*ax;uz=vx*ay-vy*ax;
            double n=Math.sqrt(ux*ux+uy*uy+uz*uz);ux/=n;uy/=n;uz/=n;
            wx=vy*uz-vz*uy;wy=vz*ux-vx*uz;wz=vx*uy-vy*ux;
        }
        double[][] result=new double[13][3];
        for (int i=0;i<result.length;i++)
        {
            double t=i/12.0;
            double a=(i==0 || i==12)?0:Math.sin(seed*.173+i*12.9898)*.12;
            double b=(i==0 || i==12)?0:Math.sin(seed*.287+i*7.531)*.08;
            result[i][0]=ox+(.5+dx-ox)*t+a*ux+b*wx;
            result[i][1]=oy+(.5+dy-oy)*t+a*uy+b*wy;
            result[i][2]=oz+(.5+dz-oz)*t+a*uz+b*wz;
        }
        return result;
    }
    private static boolean finite(double value){return !Double.isNaN(value) && !Double.isInfinite(value);}
}
