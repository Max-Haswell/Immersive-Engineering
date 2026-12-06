package net.minecraftforge.client.model.obj;
import java.util.*;import org.lwjgl.opengl.GL11;
public class WavefrontObject {public java.util.List<GroupObject> groupObjects=Arrays.asList(new GroupObject("shield"),new GroupObject("shield_glass"),new GroupObject("flash"),new GroupObject("shock"));
 public static boolean fail;public void renderOnly(String name){GL11.log.add("render:"+name+":"+GL11.blend+":"+GL11.depth+":"+GL11.cull+":"+GL11.alpha);if(fail)throw new RuntimeException();}
}
