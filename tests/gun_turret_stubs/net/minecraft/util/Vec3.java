package net.minecraft.util;
public class Vec3 {
 public double xCoord,yCoord,zCoord;
 public double distanceTo(Vec3 b){double x=xCoord-b.xCoord,y=yCoord-b.yCoord,z=zCoord-b.zCoord;return Math.sqrt(x*x+y*y+z*z);}
 public static Vec3 createVectorHelper(double x,double y,double z){Vec3 v=new Vec3();v.xCoord=x;v.yCoord=y;v.zCoord=z;return v;}
}
