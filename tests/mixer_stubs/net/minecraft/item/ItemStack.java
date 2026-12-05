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
    public ItemStack copy() { ItemStack copy = new ItemStack(item, stackSize); copy.energy = energy; return copy; }
}
