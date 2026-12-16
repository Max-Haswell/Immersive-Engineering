package net.minecraft.client.model;
import java.util.*;
public class ModelRenderer {
 public boolean isHidden; public List<Object> cubeList=new ArrayList<Object>(); public List<ModelRenderer> children=new ArrayList<ModelRenderer>();
 public ModelRenderer(ModelBase model,int x,int y){}public void addBox(float x,float y,float z,int w,int h,int d,float scale){}public void addChild(ModelRenderer child){children.add(child);}
 public void render(float scale){for(ModelRenderer child:children)child.render(scale);}
}
