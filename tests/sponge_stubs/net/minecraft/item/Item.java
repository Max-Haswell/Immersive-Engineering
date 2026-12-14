package net.minecraft.item;
import net.minecraft.block.Block;
public class Item { public static Object getItemFromBlock(Block b){return b==null || !b.hasItem?null:b;} }
