package net.minecraft.nbt;
public class NBTTagCompound {
    private int energy;
    public int getInteger(String key) { return energy; }
    public void setInteger(String key, int value) { energy=value; }
}
