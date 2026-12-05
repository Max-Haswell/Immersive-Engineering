package net.minecraft.item;
import net.minecraft.block.Block;
public class ItemStack {
    private final Item item;
    public int stackSize;
    public int energy;
    public ItemStack(Item item) { this(item, 1); }
    public ItemStack(Item item, int size) { this.item = item; this.stackSize = size; }
    public ItemStack(Block block) { this(new Item()); }
    public Item getItem() { return item; }
    public int getMaxStackSize() { return 64; }
    public boolean isItemEqual(ItemStack other) { return other != null && item == other.item; }
    public static boolean areItemStackTagsEqual(ItemStack a, ItemStack b) { return a.energy == b.energy; }
    public net.minecraft.nbt.NBTTagCompound writeToNBT(net.minecraft.nbt.NBTTagCompound n) { n.setInteger("item", System.identityHashCode(item)); n.setInteger("size",stackSize); n.setInteger("energy",energy); return n; }
    public ItemStack copy() { ItemStack copy = new ItemStack(item, stackSize); copy.energy = energy; return copy; }
}
