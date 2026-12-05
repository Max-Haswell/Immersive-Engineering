package net.minecraft.nbt;
import java.util.ArrayList;
public class NBTTagList {
    private final ArrayList<NBTTagCompound> tags = new ArrayList<NBTTagCompound>();
    public void appendTag(NBTTagCompound tag) { tags.add(tag); }
    public int tagCount() { return tags.size(); }
    public NBTTagCompound getCompoundTagAt(int i) { return tags.get(i); }
}
