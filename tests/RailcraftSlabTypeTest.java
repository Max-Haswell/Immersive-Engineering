import blusunrize.immersiveengineering.common.util.compat.RailcraftSlabType;
import java.lang.reflect.Method;
public class RailcraftSlabTypeTest {
 public static class Slab {
  public boolean both;public Object type;
  public Boolean isDouble(){return both;}public Object bottom(){return type;}
 }
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args)throws Exception {
  Method doubled=Slab.class.getMethod("isDouble"),bottom=Slab.class.getMethod("bottom");Slab slab=new Slab();
  slab.type=new String("STEEL");check(RailcraftSlabType.isSingleSteel(slab,doubled,bottom));
  slab.both=true;check(!RailcraftSlabType.isSingleSteel(slab,doubled,bottom));slab.both=false;
  slab.type="WOOD";check(!RailcraftSlabType.isSingleSteel(slab,doubled,bottom));slab.type=null;check(!RailcraftSlabType.isSingleSteel(slab,doubled,bottom));
  check(!RailcraftSlabType.isSingleSteel(null,doubled,bottom) && !RailcraftSlabType.isSingleSteel(slab,null,bottom));
  check(!RailcraftSlabType.isSingleSteel(new Object(),doubled,bottom));
 }
}
