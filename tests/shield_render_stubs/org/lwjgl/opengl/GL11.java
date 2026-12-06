package org.lwjgl.opengl;
import java.util.*;
public class GL11 {
 public static final int GL_ENABLE_BIT=1,GL_CURRENT_BIT=2,GL_TEXTURE_BIT=4,GL_COLOR_BUFFER_BIT=8,GL_DEPTH_BUFFER_BIT=16,GL_BLEND=32,GL_ALPHA_TEST=64,GL_GREATER=128,GL_CULL_FACE=256;
 public static List<String> log=new ArrayList<String>(); public static boolean depth=true,blend=false,cull=true,alpha=false; private static boolean[] saved;
 public static void reset(){log.clear();depth=true;blend=false;cull=true;alpha=false;}
 public static void glPushMatrix(){log.add("pushMatrix");}public static void glPopMatrix(){log.add("popMatrix");}
 public static void glPushAttrib(int flags){saved=new boolean[]{depth,blend,cull,alpha};log.add("pushAttrib:"+flags);}
 public static void glPopAttrib(){depth=saved[0];blend=saved[1];cull=saved[2];alpha=saved[3];log.add("popAttrib");}
 public static void glRotatef(float v,float x,float y,float z){log.add("rotate:"+v+":"+x+":"+y+":"+z);}
 public static void glScalef(float x,float y,float z){log.add("scale:"+x+":"+y+":"+z);}
 public static void glTranslatef(float x,float y,float z){log.add("translate:"+x+":"+y+":"+z);}
 public static void glColor4f(float r,float g,float b,float a){}
 public static void glEnable(int n){if(n==GL_BLEND)blend=true;if(n==GL_ALPHA_TEST)alpha=true;}
 public static void glDisable(int n){if(n==GL_CULL_FACE)cull=false;}
 public static void glDepthMask(boolean b){depth=b;}
 public static void glAlphaFunc(int func,float val){log.add("alpha:"+func+":"+val);}
}
