import blusunrize.immersiveengineering.common.blocks.metal.GardenClochePorts;
public class GardenClochePortsTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  for(int facing=2;facing<=5;facing++) for(int side=0;side<=5;side++) {
   int back=facing==2?3:facing==3?2:facing==4?5:4;
   check(GardenClochePorts.middleOutput(1,facing,side)==(side==back));
   check(!GardenClochePorts.middleOutput(0,facing,side));
   check(!GardenClochePorts.middleOutput(2,facing,side));
   check(!GardenClochePorts.middleOutput(3,facing,side));
  }
  check(!GardenClochePorts.middleOutput(1,-1,3) && !GardenClochePorts.middleOutput(1,2,-1));
 }
}
