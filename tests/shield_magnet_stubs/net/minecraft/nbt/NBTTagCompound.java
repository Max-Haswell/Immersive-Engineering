package net.minecraft.nbt;
import java.util.HashMap;
public class NBTTagCompound {
 private final HashMap<String,Object> values=new HashMap<String,Object>();
 public boolean getBoolean(String k){return Boolean.TRUE.equals(values.get(k));}
 public void setBoolean(String k,boolean v){values.put(k,v);}
 public boolean hasKey(String k){return values.containsKey(k);}
 public int getInteger(String k){Object v=values.get(k);return v instanceof Integer?(Integer)v:0;}
 public void setInteger(String k,int v){values.put(k,v);}
 public void removeTag(String k){values.remove(k);}
}
