import blusunrize.immersiveengineering.common.blocks.turret.TurretMotionEnvelope;
import blusunrize.immersiveengineering.common.blocks.turret.TurretPoseClearance;
import java.util.*;
public class TurretPoseClearanceTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static String key(int x,int y,int z){return x+","+y+","+z;}
 static class Space implements TurretMotionEnvelope.Space {
  Set<String> blocked=new HashSet<String>(),unloaded=new HashSet<String>(); int reads; boolean fail,mutate;String first;
  public boolean loaded(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
  public boolean empty(int x,int y,int z){if(fail)throw new IllegalStateException();if(++reads==1)first=key(x,y,z);if(mutate && reads==2)blocked.add(first);return !blocked.contains(key(x,y,z));}
 }
 public static void main(String[] args){
  check(TurretPoseClearance.bounds(Double.NaN,0)==null && TurretPoseClearance.bounds(0,Double.POSITIVE_INFINITY)==null);
  double[] b=TurretPoseClearance.bounds(0,0);check(b[0]<0 && b[1]>.8 && b[2]<0 && b[3]<=.75 && b[4]==1.9375 && b[5]==1);
  Space s=new Space();s.blocked.add(key(0,63,0)); // a normal supporting floor is outside this resting pose
  check(TurretPoseClearance.clear(s,0,64,0,256,0,0));
  s.blocked.add(key(0,64,-1));check(!TurretPoseClearance.clear(s,0,64,0,256,0,0));s.blocked.remove(key(0,64,-1));
  s.unloaded.add(key(0,64,-1));check(!TurretPoseClearance.clear(s,0,64,0,256,0,0));s.unloaded.clear();
  s.reads=0;s.mutate=true;check(!TurretPoseClearance.clear(s,0,64,0,256,0,0));s.mutate=false;s.blocked.clear();
  s.fail=true;check(!TurretPoseClearance.clear(s,0,64,0,256,0,0));s.fail=false;
  check(!TurretPoseClearance.clear(s,Integer.MAX_VALUE,64,0,256,90,45));
  check(TurretPoseClearance.sweepBounds(Double.NaN,0,0,0)==null);
  check(TurretPoseClearance.sweepBounds(179,0,-179,0).length==1); // short arc across the wrap
  check(TurretPoseClearance.sweepBounds(-90,-90,90,90).length==18);
  check(TurretPoseClearance.clearSweep(s,0,64,0,256,0,0,0,0));
  s.blocked.add(key(0,64,-1));check(!TurretPoseClearance.clearSweep(s,0,64,0,256,0,0,90,0));s.blocked.clear();
  // For every sampled interpolation point, its full rotated box is inside
  // the corresponding swept box; includes paired yaw/pitch and wrap cases.
  for(double[] path:new double[][]{{0,0,90,45},{170,-20,190,40},{-90,0,90,-90},{0,-90,0,90}}){
   double[][] swept=TurretPoseClearance.sweepBounds(path[0],path[1],path[2],path[3]);
   double dy=path[2]-path[0],dp=path[3]-path[1];
   if(dy>=180)dy-=360;if(dy< -180)dy+=360;if(dp>=180)dp-=360;if(dp< -180)dp+=360;
   for(int seg=0;seg<swept.length;seg++)for(int sample=0;sample<=20;sample++){
    double t=(seg+sample/20.0)/swept.length;double[] pose=TurretPoseClearance.bounds(path[0]+dy*t,path[1]+dp*t);
    for(int a=0;a<3;a++)check(swept[seg][a]<=pose[a]+1e-8 && swept[seg][a+3]>=pose[a+3]-1e-8);
   }
  }
  for(int yaw=-180;yaw<=180;yaw+=15)for(int pitch=-90;pitch<=90;pitch+=15){
   double[] a=TurretPoseClearance.bounds(yaw,pitch);for(double v:a)check(!Double.isNaN(v) && !Double.isInfinite(v));
   check(a[0]<=a[3] && a[1]<=a[4] && a[2]<=a[5]);
  }
 }
}
