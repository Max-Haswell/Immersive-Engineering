package net.minecraft.nbt;
import java.util.*;
public class NBTTagCompound extends NBTBase {
 public java.util.Map<String,NBTBase> data=new HashMap<String,NBTBase>(); public int custom;
 public boolean hasKey(String s){return data.containsKey(s);} public NBTBase getTag(String s){return data.get(s);} public void setTag(String s,NBTBase n){data.put(s,n);}
 public NBTTagCompound copy(){NBTTagCompound c=new NBTTagCompound();c.custom=custom;for(String k:data.keySet()){NBTBase b=data.get(k);if(b instanceof NBTTagList){NBTTagList n=new NBTTagList();n.count=((NBTTagList)b).count;c.data.put(k,n);}else c.data.put(k,b);}return c;}
}
