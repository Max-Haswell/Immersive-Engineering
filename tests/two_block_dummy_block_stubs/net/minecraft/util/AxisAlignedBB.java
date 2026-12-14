package net.minecraft.util;
public class AxisAlignedBB {
 public double minX,minY,minZ,maxX,maxY,maxZ;
 public static AxisAlignedBB getBoundingBox(double x,double y,double z,double X,double Y,double Z){AxisAlignedBB a=new AxisAlignedBB();a.minX=x;a.minY=y;a.minZ=z;a.maxX=X;a.maxY=Y;a.maxZ=Z;return a;}
 public MovingObjectPosition calculateIntercept(Vec3 a,Vec3 b){
  double[] p={a.xCoord,a.yCoord,a.zCoord},d={b.xCoord-a.xCoord,b.yCoord-a.yCoord,b.zCoord-a.zCoord};
  double[] lo={minX,minY,minZ},hi={maxX,maxY,maxZ};int[] sides={4,0,2};double best=Double.POSITIVE_INFINITY;int side=-1;
  for(int axis=0;axis<3;axis++)if(d[axis]!=0)for(int face=0;face<2;face++){
   double t=((face==0?lo[axis]:hi[axis])-p[axis])/d[axis];if(t<0 || t>1 || t>=best)continue;
   int j=(axis+1)%3,k=(axis+2)%3;double v=p[j]+d[j]*t,w=p[k]+d[k]*t;
   if(v>=lo[j] && v<=hi[j] && w>=lo[k] && w<=hi[k]){best=t;side=sides[axis]+face;}
  }
  return side<0?null:new MovingObjectPosition(0,0,0,side,Vec3.createVectorHelper(p[0]+d[0]*best,p[1]+d[1]*best,p[2]+d[2]*best));
 }
}
