import blusunrize.immersiveengineering.client.render.AutoWorkbenchItemPath;
public class AutoWorkbenchItemPathTest {
 static void check(boolean v) { if(!v)throw new AssertionError(); }
 static void near(float a,float b) { check(Math.abs(a-b)<.0001f); }
 static void continuous(float t) {
  float[] a=AutoWorkbenchItemPath.position(t-.0001f,false), b=AutoWorkbenchItemPath.position(t+.0001f,false);
  for(int i=0;i<3;i++) check(Math.abs(a[i]-b[i])<.001f);
 }
 public static void main(String[] args) {
  check(AutoWorkbenchItemPath.position(9,false)==null && AutoWorkbenchItemPath.position(180,false)==null);
  check(AutoWorkbenchItemPath.position(Float.NaN,false)==null && AutoWorkbenchItemPath.position(Float.POSITIVE_INFINITY,false)==null);
  for(float t:new float[]{19,24,40,60,80,100,116,132,142,162,172}) continuous(t);
  float[] start=AutoWorkbenchItemPath.position(24,false), lift=AutoWorkbenchItemPath.position(60,false), end=AutoWorkbenchItemPath.position(172,false);
  near(start[0],-.5f);near(start[2],-.4375f);near(lift[0],.5f);near(lift[1],.40625f);near(end[0],1.5f);near(end[2],.5625f);
  check(AutoWorkbenchItemPath.position(20,false,-1,2)==null && AutoWorkbenchItemPath.position(20,false,0,17)==null);
  for(int count=1;count<=16;count++)for(int index=0;index<count;index++)for(int t=10;t<180;t++) {
   float[] normal=AutoWorkbenchItemPath.position(t,false,index,count),mirror=AutoWorkbenchItemPath.position(t,true,index,count);
   near(normal[0]+mirror[0],1);near(normal[1],mirror[1]);near(normal[2],mirror[2]);near(normal[3],mirror[3]);
   for(float value:normal)check(!Float.isNaN(value) && !Float.isInfinite(value));
  }
  for(int count=2;count<=6;count++)for(int index=0;index<count;index++) {
   int row=index/2;
   for(float boundary:new float[]{19+row*4,24+row*4}) {
    float[] before=AutoWorkbenchItemPath.position(boundary-.0001f,false,index,count);
    float[] after=AutoWorkbenchItemPath.position(boundary+.0001f,false,index,count);
    for(int axis=0;axis<3;axis++)check(Math.abs(before[axis]-after[axis])<.001f);
   }
  }
  float[] earlyFirst=AutoWorkbenchItemPath.position(18,false,0,4),earlySecondRow=AutoWorkbenchItemPath.position(18,false,2,4);
  check(earlySecondRow[1]>earlyFirst[1] && earlySecondRow[2]>earlyFirst[2]);
  float[] single=AutoWorkbenchItemPath.position(50,false,0,1),base=AutoWorkbenchItemPath.position(50,false);
  for(int i=0;i<4;i++)near(single[i],base[i]);
  for(int t=10;t<180;t++) {
   float[] normal=AutoWorkbenchItemPath.position(t,false), mirror=AutoWorkbenchItemPath.position(t,true);
   near(normal[0]+mirror[0],1);near(normal[1],mirror[1]);near(normal[2],mirror[2]);near(normal[3],mirror[3]);
   for(float value:normal)check(!Float.isNaN(value) && !Float.isInfinite(value));
  }
 }
}
