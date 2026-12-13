import blusunrize.immersiveengineering.common.blocks.turret.TurretMotionEnvelope;
import java.util.*;
public final class TurretMotionEnvelopeTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static String key(int x,int y,int z){return x+","+y+","+z;}
 static class View implements TurretMotionEnvelope.Space {
  Set<String> blocked=new HashSet<String>(),unloaded=new HashSet<String>();int reads;boolean failed,mutate;String first;
  public boolean loaded(int x,int y,int z){return !unloaded.contains(key(x,y,z));}
  public boolean empty(int x,int y,int z){reads++;if(failed)throw new IllegalStateException();if(reads==1)first=key(x,y,z);if(mutate && reads==2)blocked.add(first);return !blocked.contains(key(x,y,z));}
 }
 public static void main(String[] args){
  check(!TurretMotionEnvelope.contains(0,0,0) && !TurretMotionEnvelope.contains(0,1,0));
  check(TurretMotionEnvelope.contains(-1,0,0) && TurretMotionEnvelope.contains(1,1,1));
  check(TurretMotionEnvelope.contains(2,0,0) && !TurretMotionEnvelope.contains(3,0,0));View v=new View();check(TurretMotionEnvelope.clear(v,0,64,0,256) && v.reads>0);
  int cells=0;for(int y=-1;y<=2;y++)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
   if(!TurretMotionEnvelope.contains(x,y,z))continue;cells++;String at=key(x,64+y,z);
   v.blocked.add(at);check(!TurretMotionEnvelope.clear(v,0,64,0,256));v.blocked.clear();
   v.unloaded.add(at);check(!TurretMotionEnvelope.clear(v,0,64,0,256));v.unloaded.clear();
  }
  check(cells>10);v.mutate=true;v.reads=0;check(!TurretMotionEnvelope.clear(v,0,64,0,256));v.mutate=false;v.blocked.clear();
  v.failed=true;check(!TurretMotionEnvelope.clear(v,0,64,0,256));v.failed=false;
  check(!TurretMotionEnvelope.clear(v,0,0,0,256) && !TurretMotionEnvelope.clear(v,0,254,0,256));
  check(!TurretMotionEnvelope.clear(v,Integer.MAX_VALUE,64,0,256) && !TurretMotionEnvelope.clear(v,0,64,Integer.MIN_VALUE,256));
  check(!TurretMotionEnvelope.clear(null,0,64,0,256));
 }
}
