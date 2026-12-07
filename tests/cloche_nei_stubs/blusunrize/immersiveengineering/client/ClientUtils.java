package blusunrize.immersiveengineering.client;
public class ClientUtils {
 public static net.minecraftforge.fluids.FluidStack drawnFluid;
 public static void drawRepeatedFluidStackIcon(net.minecraftforge.fluids.FluidStack stack,float x,float y,float w,float h){drawnFluid=stack.copy();}
 public static final FakeFont FONT=new FakeFont(); public static FakeFont font(){return FONT;}
 public static class FakeFont { public final java.util.List<String> drawn=new java.util.ArrayList<String>();public int drawString(String s,int x,int y,int color,boolean shadow){drawn.add(s);return 0;} }
}
