package net.minecraft.item;
import java.util.IdentityHashMap;import net.minecraft.block.Block;
public class Item {
 private static final IdentityHashMap<Block,Item> ITEMS=new IdentityHashMap<Block,Item>();
 public static Item getItemFromBlock(Block block){Item i=ITEMS.get(block);if(i==null){i=new Item();ITEMS.put(block,i);}return i;}
}
