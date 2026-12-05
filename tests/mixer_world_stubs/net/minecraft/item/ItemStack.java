package net.minecraft.item;
import net.minecraft.block.Block;
public class ItemStack {
    private final Item item; private final int damage;
    public ItemStack(Block b, int meta) { item = new Item(b); damage=meta; }
    public Item getItem() { return item; }
    public int getItemDamage() { return damage; }
}
