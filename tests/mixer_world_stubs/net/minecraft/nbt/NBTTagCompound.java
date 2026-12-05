package net.minecraft.nbt;
import java.util.HashMap;
public class NBTTagCompound {
    private final HashMap<String,Object> data = new HashMap<String,Object>();
    public void setInteger(String key,int value) { data.put(key,value); }
    public int getInteger(String key) { Object v=data.get(key); return v==null?0:(Integer)v; }
    public void setBoolean(String key,boolean value) { data.put(key,value); }
    public boolean getBoolean(String key) { Object v=data.get(key); return v!=null&&(Boolean)v; }
    public void setIntArray(String key,int[] value) { data.put(key,value.clone()); }
    public int[] getIntArray(String key) { return ((int[])data.get(key)).clone(); }
}
