import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheVisualState;
public class GardenClocheVisualStateTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  GardenClocheVisualState server=new GardenClocheVisualState(), client=new GardenClocheVisualState();
  check(!server.isActive() && server.frame(0)==0);
  check(server.updateServer(true,8,false,1f));
  check(!server.updateServer(true,16,false,1f));
  client.read(server.isActive(),16,server.isStem(),server.getMultiplier());
  check(client.frame(.5f)==20);client.tickClient();check(client.frame(0)==24);
  check(client.frame(-100)==24 && client.frame(100)==32 && client.frame(Float.NaN)==24);
  check(server.updateServer(false,24,false,1f));client.read(false,24,false,1f);client.tickClient();check(client.frame(.5f)==24);
  client.read(true,1280,true,1.25f);check(client.frame(1)==1285);client.tickClient();check(client.frame(0)==1285);
  client.read(true,2559,false,4f);client.tickClient();check(client.frame(1)==2560);
  client.read(true,50,false,Float.NaN);check(client.getMultiplier()==1f);
  client.read(true,-4,false,8f);check(client.frame(0)==0 && client.getMultiplier()==4f);
  for(int i=0;i<61;i++)client.tickClient();check(!client.isActive());float stopped=client.frame(0);client.tickClient();check(client.frame(1)==stopped);
  client.read(true,7,false,1f);check(client.isActive() && client.frame(0)==7);
  client.read(true,10,false,1f,200);client.tickClient();check(client.frame(0)==26 && client.getSpeedPercent()==200);
  client.read(true,10,false,1f,25);client.tickClient();check(client.frame(0)==12);
  check(client.updateServer(true,12,false,1f,400) && client.frame(1)==44);
  client.read(true,8,false,.5f,100);client.tickClient();check(client.frame(0)==12 && client.getMultiplier()==.5f);
  client.read(true,0,false,1f,100,100,8);check(Math.abs(client.frame(0)-.08f)<.0001f);
  check(Math.abs(client.frame(.5f)-.12f)<.0001f);client.tickClient();check(Math.abs(client.frame(0)-.16f)<.0001f);
  client.read(false,2,false,1f,100,100,60);check(Math.abs(client.frame(1)-2.6f)<.0001f);
  client.read(true,2559,false,1f,100,1000,999);client.tickClient();check(client.frame(1)==2560f);


 }
}
