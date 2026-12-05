package net.minecraft.block;
import net.minecraft.item.Item;
public class Block {
    public final String name;
    public Block(String name) { this.name=name; }
    public static Block getBlockFromItem(Item item) { return item.block; }
}
