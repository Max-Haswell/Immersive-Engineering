import blusunrize.immersiveengineering.client.render.GardenClocheRenderGeometry;
public class GardenClocheRenderGeometryTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static boolean equal(double a,double b){return Math.abs(a-b)<1e-6;}
 public static void main(String[] args){
  double[] a=GardenClocheRenderGeometry.bush(0), b=GardenClocheRenderGeometry.bush(1);
  check(a[0]>b[0] && a[3]<b[3] && a[4]<b[4] && b[0]>=.125 && b[3]<=.875 && b[4]<2.45);
  double[] h0=GardenClocheRenderGeometry.hanging(0),h1=GardenClocheRenderGeometry.hanging(1);
  check(h0[0]>h1[0] && h1[0]>=1.065 && equal(h0[0]+h0[1],h1[0]+h1[1]));
  check(equal(GardenClocheRenderGeometry.bush(Float.NaN)[0],a[0]));
  check(equal(GardenClocheRenderGeometry.hanging(Float.POSITIVE_INFINITY)[0],h1[0]));
  check(equal(GardenClocheRenderGeometry.bush(-5)[0],a[0]));
  double[] span=GardenClocheRenderGeometry.thinSpan();check(span[0]>.30 && span[1]<.70 && equal(span[0]+span[1],1));
 }
}
