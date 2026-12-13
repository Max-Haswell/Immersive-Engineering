package net.minecraft.nbt;
import java.util.HashMap;
import java.util.Map;
public class NBTTagCompound extends NBTBase {
 private final Map<String,NBTBase> values=new HashMap<String,NBTBase>();
 private static class IntTag extends NBTBase { final int value;IntTag(int v){value=v;}public NBTBase copy(){return new IntTag(value);} }
 private static class LongTag extends NBTBase { final long value;LongTag(long v){value=v;}public NBTBase copy(){return new LongTag(value);} }
 public void setInteger(String k,int v){values.put(k,new IntTag(v));}
 public void setLong(String k,long v){values.put(k,new LongTag(v));}
 public void setTag(String k,NBTBase v){values.put(k,v);}
 public NBTBase getTag(String k){return values.get(k);}
 public boolean hasKey(String k){return values.containsKey(k);}
 public boolean hasKey(String k,int type){NBTBase v=values.get(k);return type==3?v instanceof IntTag:type==4?v instanceof LongTag:type==10 && v instanceof NBTTagCompound;}
 public int getInteger(String k){return ((IntTag)values.get(k)).value;}
 public long getLong(String k){return ((LongTag)values.get(k)).value;}
 public NBTTagCompound getCompoundTag(String k){return (NBTTagCompound)values.get(k);}
 public void removeTag(String k){values.remove(k);}
 public NBTBase copy(){NBTTagCompound n=new NBTTagCompound();for(String k:values.keySet())n.values.put(k,values.get(k).copy());return n;}
}
