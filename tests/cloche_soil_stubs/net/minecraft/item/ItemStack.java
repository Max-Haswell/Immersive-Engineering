package net.minecraft.item;
import net.minecraft.block.Block;
public class ItemStack {
 private final Item item; private final int damage; public int stackSize=1;
 public ItemStack(Block block,int metadata) { item=block.item; damage=metadata; }
 public ItemStack(Item item,int metadata) { this.item=item; damage=metadata; }
 public Item getItem(){return item;} public int getItemDamage(){return damage;}
}
