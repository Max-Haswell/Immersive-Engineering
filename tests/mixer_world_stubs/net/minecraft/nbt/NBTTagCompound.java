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
    public void setTag(String key,NBTTagCompound value) { data.put(key,value); }
    public boolean hasKey(String key,int type) { return type==10 && data.get(key) instanceof NBTTagCompound; }
    public NBTTagCompound getCompoundTag(String key) { Object v=data.get(key); return v instanceof NBTTagCompound ? (NBTTagCompound)v : new NBTTagCompound(); }
    public NBTTagCompound copy() {
        NBTTagCompound result=new NBTTagCompound();
        for (String key : data.keySet()) {
            Object value=data.get(key);
            result.data.put(key,value instanceof int[] ? ((int[])value).clone() : value instanceof NBTTagCompound ? ((NBTTagCompound)value).copy() : value);
        }
        return result;
    }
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
