import blusunrize.immersiveengineering.common.blocks.metal.MixerParticleLogic;
public class MixerParticleLogicTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static boolean near(double a,double b){return Math.abs(a-b)<1e-6;}
 public static void main(String[] args){
  check(MixerParticleLogic.position(false,8000,8000,0,1)==null);
  check(MixerParticleLogic.position(true,0,8000,0,1)==null);
  check(MixerParticleLogic.position(true,10,0,0,1)==null);
  check(MixerParticleLogic.position(true,10,8000,Float.NaN,1)==null);
  check(MixerParticleLogic.position(true,10,8000,0,Float.NaN)==null);
  double[] full=MixerParticleLogic.position(true,8000,8000,0,1);
  check(near(full[0],1.3125) && near(full[1],1.02) && near(full[2],.5));
  double[] p=MixerParticleLogic.position(true,4000,8000,90,1);
  check(near(p[0],.5) && near(p[1],.4575) && near(p[2],1.3125));
  double[] low=MixerParticleLogic.position(true,100,8000,0,1);
  check(low[0]>1 && low[0]<1.3125 && near(low[1],-.0909375));
  double[] clamped=MixerParticleLogic.position(true,Integer.MAX_VALUE,8000,0,-1);
  check(near(clamped[0],.5) && near(clamped[1],1.02));
 }
}
