import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchVisualState;
public class AutoWorkbenchVisualStateTest {
 static void check(boolean value) { if (!value) throw new AssertionError(); }
 static void near(float a,float b) { check(Math.abs(a-b)<.0001f); }
 public static void main(String[] args) {
  AutoWorkbenchVisualState server=new AutoWorkbenchVisualState(),client=new AutoWorkbenchVisualState();
  check(!server.updateServer(false,0));
  check(server.updateServer(true,1));client.receive(server.isActive(),server.getProgress());
  near(client.frame(0),1);near(client.frame(1),2);near(client.frame(Float.NaN),1);
  client.tickClient();check(!server.updateServer(true,2));near(client.frame(-4),2);near(client.frame(3),3);
  check(server.updateServer(false,2));client.receive(server.isActive(),server.getProgress());
  client.tickClient();near(client.frame(.8f),2);
  check(server.updateServer(true,1));check(server.updateServer(true,10));
  check(!server.updateServer(true,11));check(server.updateServer(true,11)); // unexpected repeat resynchronizes
  check(server.updateServer(false,11));check(!server.updateServer(false,11));
  client.receive(true,999);client.tickClient();near(client.frame(1),179);
  client.receive(false,-5);near(client.frame(1),0);
  near(AutoWorkbenchVisualState.lift(40),0);near(AutoWorkbenchVisualState.lift(60),.3125f);
  near(AutoWorkbenchVisualState.lift(80),.3125f);near(AutoWorkbenchVisualState.lift(100),0);
  near(AutoWorkbenchVisualState.press(132),0);near(AutoWorkbenchVisualState.press(142),1);
  near(AutoWorkbenchVisualState.press(162),1);near(AutoWorkbenchVisualState.press(172),0);
  near(AutoWorkbenchVisualState.drill(40),0);near(AutoWorkbenchVisualState.drill(100),0);
  check(AutoWorkbenchVisualState.drill(63)>0 && AutoWorkbenchVisualState.drill(63)<360);
  near(AutoWorkbenchVisualState.lift(Float.NaN),0);near(AutoWorkbenchVisualState.press(Float.POSITIVE_INFINITY),0);
  near(AutoWorkbenchVisualState.drill(Float.NEGATIVE_INFINITY),0);
  for(int i=0;i<180;i++) {
   float lift=AutoWorkbenchVisualState.lift(i),press=AutoWorkbenchVisualState.press(i),drill=AutoWorkbenchVisualState.drill(i);
   check(lift>=0 && lift<=.3125f && press>=0 && press<=1 && drill>=0 && drill<360);
  }
 }
}
