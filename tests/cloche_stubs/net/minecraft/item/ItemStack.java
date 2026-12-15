package net.minecraft.item;
public class ItemStack {
    public final String item, tag;
    public final int max;
    public int stackSize;
    public ItemStack(String item, int size, int max, String tag) { this.item=item; this.stackSize=size; this.max=max; this.tag=tag; }
    public ItemStack copy() { return new ItemStack(item, stackSize, max, tag); }
    public int getMaxStackSize() { return "dynamic".equals(item) && stackSize>4 ? 4 : max; }
    public boolean isItemEqual(ItemStack other) { return item.equals(other.item); }
    public static boolean areItemStackTagsEqual(ItemStack a, ItemStack b) { return java.util.Objects.equals(a.tag,b.tag); }
}
