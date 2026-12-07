import java.util.List;
import blusunrize.immersiveengineering.client.render.MixerFluidSurface;
public class MixerFluidSurfaceTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static boolean near(double a,double b){return Math.abs(a-b)<1e-8;}
 public static void main(String[] args){
  check(MixerFluidSurface.layout(null,8000).isEmpty());
  check(MixerFluidSurface.layout(new int[]{5},0).isEmpty());
  check(MixerFluidSurface.layout(new int[]{0,-1},8000).isEmpty());
  List<MixerFluidSurface.Layer> l=MixerFluidSurface.layout(new int[]{1000,3000,4000},8000);
  check(l.size()==3 && l.get(0).index==0 && l.get(2).index==2);
  check(near(l.get(0).y,.015625) && near(l.get(1).y,.4375) && near(l.get(2).y,1));
  check(near(l.get(0).halfWidth,.8125) && near(l.get(2).halfWidth,.8125));
  l=MixerFluidSurface.layout(new int[]{100,0,Integer.MAX_VALUE,100},8000);
  check(l.size()==2 && l.get(1).index==2 && near(l.get(1).y,1));
  check(l.get(0).halfWidth>.5 && l.get(0).halfWidth<.8125);
  check(MixerFluidSurface.layout(new int[]{8000},8000).size()==1);
 }
}
