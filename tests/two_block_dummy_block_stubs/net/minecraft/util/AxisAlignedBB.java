package net.minecraft.util;
public class AxisAlignedBB {
 public double minX,minY,minZ,maxX,maxY,maxZ;
 public static AxisAlignedBB getBoundingBox(double x,double y,double z,double X,double Y,double Z){AxisAlignedBB a=new AxisAlignedBB();a.minX=x;a.minY=y;a.minZ=z;a.maxX=X;a.maxY=Y;a.maxZ=Z;return a;}
}
