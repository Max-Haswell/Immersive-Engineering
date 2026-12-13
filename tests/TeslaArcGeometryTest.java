import blusunrize.immersiveengineering.client.render.TeslaArcGeometry;
public class TeslaArcGeometryTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static boolean eq(double a,double b){return Math.abs(a-b)<1e-9;}
 public static void main(String[] args){
  double[][] a=TeslaArcGeometry.points(3,-2,1,12), b=TeslaArcGeometry.points(3,-2,1,12), c=TeslaArcGeometry.points(3,-2,1,13);
  check(a.length==13 && eq(a[0][0],.5) && eq(a[0][1],.85) && eq(a[0][2],.5));
  check(eq(a[12][0],3.5) && eq(a[12][1],-1.5) && eq(a[12][2],1.5));
  for(int i=0;i<a.length;i++) for(int axis=0;axis<3;axis++) check(eq(a[i][axis],b[i][axis]));
  check(!eq(a[5][0],c[5][0]));
  double[][] full=TeslaArcGeometry.pointsFrom(.5,1.625,.5,3,-2,1,12);
  check(full.length==13 && eq(full[0][0],.5) && eq(full[0][1],1.625) && eq(full[0][2],.5));
  check(eq(full[12][0],3.5) && eq(full[12][1],-1.5) && eq(full[12][2],1.5));
  check(TeslaArcGeometry.pointsFrom(Double.NaN,0,0,0,0,0,1).length==0);
  check(TeslaArcGeometry.pointsFrom(0,Double.NEGATIVE_INFINITY,0,0,0,0,1).length==0);
  check(TeslaArcGeometry.pointsFrom(2.01,0,0,0,0,0,1).length==0);
  check(TeslaArcGeometry.points(Double.NaN,0,0,1).length==0);
  check(TeslaArcGeometry.points(0,Double.POSITIVE_INFINITY,0,1).length==0);
  check(TeslaArcGeometry.points(11,0,0,1).length==0);
 }
}
