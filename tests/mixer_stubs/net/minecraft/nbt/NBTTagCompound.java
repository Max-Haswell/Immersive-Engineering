package net.minecraft.nbt;
import java.util.HashMap;
import java.util.Map;
public class NBTTagCompound extends NBTBase {
    private final Map<String,Object> values = new HashMap<String,Object>();
    public boolean hasKey(String key, int type) { Object v=values.get(key); if(type==3)return v instanceof Integer; if(type==4)return v instanceof Long; if(type==8)return v instanceof String; if(type==9)return v instanceof NBTTagList; if(type==10)return v instanceof NBTTagCompound; return v!=null; }
    public void removeTag(String key) { values.remove(key); }
    public boolean hasKey(String key) { return values.containsKey(key); }
    public void setBoolean(String key, boolean value) { values.put(key, value); }
    public boolean getBoolean(String key) { Object v=values.get(key); return v instanceof Boolean && (Boolean)v; }
    public boolean equals(Object o) {
        if (!(o instanceof NBTTagCompound)) return false;
        Map<String,Object> other=((NBTTagCompound)o).values;
        if (!values.keySet().equals(other.keySet())) return false;
        for (String key:values.keySet()) { Object a=values.get(key), b=other.get(key); if (a instanceof int[] && b instanceof int[]) { if (!java.util.Arrays.equals((int[])a,(int[])b)) return false; } else if (!a.equals(b)) return false; }
        return true;
    }
    public int hashCode() { return 0; }
    private static class Primitive extends NBTBase { final Object value; Primitive(Object v){value=v;} public NBTBase copy(){return new Primitive(value);} }
    public NBTBase getTag(String key) { Object v=values.get(key);return v==null?null:v instanceof NBTBase?(NBTBase)v:new Primitive(v); }
    public void setTag(String key, NBTBase value) { values.put(key,value instanceof Primitive?((Primitive)value).value:value); }
    public void setLong(String key,long value) { values.put(key,Long.valueOf(value)); }
    public long getLong(String key) { Object v=values.get(key);return v instanceof Long?(Long)v:0; }
    public void setTag(String key, NBTTagList value) { values.put(key, value); }
    public void setTag(String key, NBTTagCompound value) { values.put(key, value); }
    public NBTTagCompound getCompoundTag(String key) { Object v=values.get(key); return v instanceof NBTTagCompound ? (NBTTagCompound)v : new NBTTagCompound(); }
    public void setIntArray(String key, int[] value) { values.put(key, value.clone()); }
    public int[] getIntArray(String key) { Object v=values.get(key); return v instanceof int[] ? ((int[])v).clone() : new int[0]; }
    public NBTTagCompound copy() { NBTTagCompound c=new NBTTagCompound(); for(String k:values.keySet()) { Object v=values.get(k); c.values.put(k,v instanceof int[] ? ((int[])v).clone() : v instanceof NBTTagCompound ? ((NBTTagCompound)v).copy() : v); } return c; }
    public NBTTagList getTagList(String key, int type) { Object v = values.get(key); return v instanceof NBTTagList ? (NBTTagList)v : new NBTTagList(); }
    public void setString(String key, String value) { values.put(key, value); }
    public String getString(String key) { Object v = values.get(key); return v instanceof String ? (String)v : ""; }
    public void setInteger(String key, int value) { values.put(key, value); }
    public int getInteger(String key) { Object v = values.get(key); return v instanceof Integer ? (Integer)v : 0; }
}
