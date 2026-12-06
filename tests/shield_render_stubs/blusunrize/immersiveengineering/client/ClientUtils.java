package blusunrize.immersiveengineering.client;
import net.minecraftforge.client.model.obj.*;import net.minecraft.util.IIcon;import org.lwjgl.opengl.GL11;
public class ClientUtils {public static WavefrontObject getModel(String s){GL11.log.add("model:"+s);return new WavefrontObject();}
 public static void bindTexture(String s){GL11.log.add("texture:"+s);} public static void bindAtlas(int i){GL11.log.add("atlas");}
 public static Tess tes(){return new Tess();}public static void tessellateWavefrontGroupObjectWithIconUVs(GroupObject g,IIcon icon){GL11.log.add("shader:"+g.name);}
 public static class Tess {public void startDrawing(int n){}public void setColorRGBA(int a,int b,int c,int d){}public void draw(){}}
}
