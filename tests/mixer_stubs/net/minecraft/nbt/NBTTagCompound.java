package net.minecraft.nbt;
import java.util.HashMap;
import java.util.Map;
public class NBTTagCompound {
    private final Map<String,Object> values = new HashMap<String,Object>();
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
