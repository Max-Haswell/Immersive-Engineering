import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLayout;
import blusunrize.immersiveengineering.client.render.TeslaArcGeometry;
import blusunrize.immersiveengineering.client.render.TeslaModelRotation;

public final class TwoBlockVisualGeometryTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception {
  check(TeslaModelRotation.forFacing(-1)==null && TeslaModelRotation.forFacing(6)==null);
  List<String> lines=Files.readAllLines(Paths.get(args[0]));
  int[][] step={{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}};
  for(int dir=0;dir<6;dir++){
   TwoBlockMachineLayout layout=TwoBlockMachineLayout.tesla(0,70,0,dir,256);
   int count=0;
   for(String line:lines)if(line.startsWith("v ")){
    String[] p=line.split("\\s+");double[] v=layout.teslaPointFromUpright(Double.parseDouble(p[1]),Double.parseDouble(p[2]),Double.parseDouble(p[3]));
    float[] rotation=TeslaModelRotation.forFacing(dir);double rad=Math.toRadians(rotation[0]), c=Math.cos(rad), sin=Math.sin(rad);
    double x=Double.parseDouble(p[1])-.5,y=Double.parseDouble(p[2])-.5,z=Double.parseDouble(p[3])-.5;
    double[] transformed=rotation[1]==1?new double[]{x+.5,c*y-sin*z+.5,sin*y+c*z+.5}
            :new double[]{c*x-sin*y+.5,sin*x+c*y+.5,z+.5};
    for(int axis=0;axis<3;axis++)check(Math.abs(v[axis]-transformed[axis])<1e-6);
    for(int a=0;a<3;a++)check(v[a]>=Math.min(0,step[dir][a])-1e-6 && v[a]<=Math.max(0,step[dir][a])+1+1e-6);
    count++;
   }
   check(count==112);
   double[] start=layout.teslaArcOrigin();double[][] arc=TeslaArcGeometry.pointsFrom(start[0],start[1],start[2],2,-1,3,42);
   check(arc.length==13);
   for(int axis=0;axis<3;axis++)check(arc[0][axis]==start[axis]);
   check(arc[12][0]==2.5 && arc[12][1]==-.5 && arc[12][2]==3.5);
  }
 }
}
