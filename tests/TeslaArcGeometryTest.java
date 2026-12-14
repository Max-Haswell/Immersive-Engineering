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
  // Offset is perpendicular even for the former fixed-jitter direction.
  for(double[] direction:new double[][]{{1,.6,-1},{0,1,0},{0,-1,0},{1,0,0}}) {
   double[][] arc=TeslaArcGeometry.pointsFrom(.5,.5,.5,direction[0],direction[1],direction[2],7);
   for(int i=1;i<12;i++) {
    double t=i/12.0, px=arc[i][0]-.5-direction[0]*t,py=arc[i][1]-.5-direction[1]*t,pz=arc[i][2]-.5-direction[2]*t;
    check(Math.abs(px*direction[0]+py*direction[1]+pz*direction[2])<1e-9);
    check(px*px+py*py+pz*pz<=.12*.12+.08*.08+1e-9);
   }
  }
  double[][] same=TeslaArcGeometry.pointsFrom(.5,.5,.5,0,0,0,2);
  check(same.length==13 && eq(same[0][0],.5) && eq(same[12][0],.5));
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
