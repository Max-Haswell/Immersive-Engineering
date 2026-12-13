import blusunrize.immersiveengineering.common.blocks.turret.TurretMotionWorldClearance;
import net.minecraft.world.World;
public final class TurretMotionWorldClearanceTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  World w=new World();w.x=1;w.y=64;w.z=0;
  check(TurretMotionWorldClearance.clear(w,0,64,0));
  w.occupied=true;check(!TurretMotionWorldClearance.clear(w,0,64,0));w.occupied=false;
  w.metadata=true;check(!TurretMotionWorldClearance.clear(w,0,64,0));w.metadata=false;
  w.tile=true;check(!TurretMotionWorldClearance.clear(w,0,64,0));w.tile=false;
  w.unloaded=true;check(!TurretMotionWorldClearance.clear(w,0,64,0) && w.unloadedReads==0);w.unloaded=false;
  w.throwsOnRead=true;check(!TurretMotionWorldClearance.clear(w,0,64,0));
  check(!TurretMotionWorldClearance.clear(null,0,64,0));
 }
}
