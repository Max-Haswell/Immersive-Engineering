import blusunrize.immersiveengineering.common.blocks.metal.MixerVisualState;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
public class MixerVisualStateTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  MixerVisualState state=new MixerVisualState();
  check(!state.isActive() && state.angle(0)==0);
  state.tick();check(state.angle(1)==0);
  check(state.setActive(true) && !state.setActive(true));
  state.tick(); check(state.angle(0)==0 && state.angle(0.5f)==4.5f && state.angle(1)==9);
  for(int i=0;i<39;i++)state.tick(); check(state.angle(1)==0 && state.angle(0)==351);
  check(state.setActive(false) && !state.setActive(false));
  state.tick(); check(state.angle(1)==0);
  check(MixerVisualState.processing(MixerProcess.Result.PROGRESSED));
  check(MixerVisualState.processing(MixerProcess.Result.COMPLETED));
  check(!MixerVisualState.processing(MixerProcess.Result.PAUSED));
  check(!MixerVisualState.processing(MixerProcess.Result.RESET));
  check(!MixerVisualState.processing(MixerProcess.Result.IDLE));
  state.setActive(true); state.tick(); check(state.angle(Float.NaN)==0 && state.angle(2)==9 && state.angle(-1)==0);
 }
}
