package net.minecraft.item;
import net.minecraft.block.Block;
public class Item {public int limit=64;public static Item getItemFromBlock(Block b){return b==null?null:b.item;}}
