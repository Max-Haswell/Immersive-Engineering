package net.minecraft.util;
public class AxisAlignedBB {
 public double a,b,c,d,e,f;
 public static AxisAlignedBB getBoundingBox(double a,double b,double c,double d,double e,double f){ AxisAlignedBB box=new AxisAlignedBB();box.a=a;box.b=b;box.c=c;box.d=d;box.e=e;box.f=f;return box; }
}
