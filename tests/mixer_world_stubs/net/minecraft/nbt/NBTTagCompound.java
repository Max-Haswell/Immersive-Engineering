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
    @Override public boolean equals(Object other) {
        if (!(other instanceof NBTTagCompound)) return false;
        HashMap<String,Object> rhs=((NBTTagCompound)other).data;
        if (!data.keySet().equals(rhs.keySet())) return false;
        for (String key : data.keySet()) {
            Object a=data.get(key), b=rhs.get(key);
            if (a instanceof int[] && b instanceof int[]) { if (!java.util.Arrays.equals((int[])a,(int[])b)) return false; }
            else if (!a.equals(b)) return false;
        }
        return true;
    }
    @Override public int hashCode() { return data.size(); }
}
