package net.minecraft.nbt;
import java.util.HashMap;
import java.util.Map;
public class NBTTagCompound {
 private final Map<String,Object> values=new HashMap<String,Object>();
 public void setInteger(String k,int v){values.put(k,Integer.valueOf(v));}
 public void setLong(String k,long v){values.put(k,Long.valueOf(v));}
 public void setTag(String k,NBTTagCompound v){values.put(k,v);}
 public boolean hasKey(String k){return values.containsKey(k);}
 public boolean hasKey(String k,int type){Object v=values.get(k);return type==3?v instanceof Integer:type==4?v instanceof Long:type==10 && v instanceof NBTTagCompound;}
 public int getInteger(String k){return ((Integer)values.get(k)).intValue();}
 public long getLong(String k){return ((Long)values.get(k)).longValue();}
 public NBTTagCompound getCompoundTag(String k){return (NBTTagCompound)values.get(k);}
 public void removeTag(String k){values.remove(k);}
}
