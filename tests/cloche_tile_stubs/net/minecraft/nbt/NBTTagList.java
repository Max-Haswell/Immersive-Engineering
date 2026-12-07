package net.minecraft.nbt;
import java.util.ArrayList;
public class NBTTagList {
    private final ArrayList<NBTTagCompound> tags = new ArrayList<NBTTagCompound>();
    public boolean equals(Object other) { return other instanceof NBTTagList && tags.equals(((NBTTagList)other).tags); }
    public int hashCode() { return 0; }
    public void appendTag(NBTTagCompound tag) { tags.add(tag); }
    public int tagCount() { return tags.size(); }
    public NBTTagCompound getCompoundTagAt(int i) { return tags.get(i); }
}
