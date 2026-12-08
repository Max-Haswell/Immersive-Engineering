package net.minecraft.util;
public class AxisAlignedBB {
 public double a,b,c,d,e,f;
 public static AxisAlignedBB getBoundingBox(double a,double b,double c,double d,double e,double f){ AxisAlignedBB box=new AxisAlignedBB();box.a=a;box.b=b;box.c=c;box.d=d;box.e=e;box.f=f;return box; }
 public AxisAlignedBB expand(double x,double y,double z){return getBoundingBox(a-x,b-y,c-z,d+x,e+y,f+z);}
 public boolean isVecInside(Vec3 v){return v.xCoord>a&&v.xCoord<d&&v.yCoord>b&&v.yCoord<e&&v.zCoord>c&&v.zCoord<f;}
 public MovingObjectPosition calculateIntercept(Vec3 p,Vec3 q){
  double[] start={p.xCoord,p.yCoord,p.zCoord},delta={q.xCoord-p.xCoord,q.yCoord-p.yCoord,q.zCoord-p.zCoord},lo={a,b,c},hi={d,e,f};double min=0,max=1;
  for(int i=0;i<3;i++){if(delta[i]==0){if(start[i]<lo[i]||start[i]>hi[i])return null;continue;}
   double t1=(lo[i]-start[i])/delta[i],t2=(hi[i]-start[i])/delta[i];if(t1>t2){double tmp=t1;t1=t2;t2=tmp;}min=Math.max(min,t1);max=Math.min(max,t2);if(min>max)return null;}
  return new MovingObjectPosition(Vec3.createVectorHelper(start[0]+min*delta[0],start[1]+min*delta[1],start[2]+min*delta[2]));
 }
 public boolean overlaps(AxisAlignedBB o){return d>o.a && a<o.d && e>o.b && b<o.e && f>o.c && c<o.f;}
}
