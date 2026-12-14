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
  for(int yaw=-180;yaw<=180;yaw+=15)for(int pitch=-90;pitch<=90;pitch+=15){
   double[] a=TurretPoseClearance.bounds(yaw,pitch);for(double v:a)check(!Double.isNaN(v) && !Double.isInfinite(v));
   check(a[0]<=a[3] && a[1]<=a[4] && a[2]<=a[5]);
  }
 }
}
