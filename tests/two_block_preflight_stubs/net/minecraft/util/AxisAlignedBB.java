package net.minecraft.util;
public class AxisAlignedBB {
 public double x,y,z,maxX,maxY,maxZ;
 public static AxisAlignedBB getBoundingBox(double x,double y,double z,double X,double Y,double Z){AxisAlignedBB b=new AxisAlignedBB();b.x=x;b.y=y;b.z=z;b.maxX=X;b.maxY=Y;b.maxZ=Z;return b;}
}
