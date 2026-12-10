package net.minecraft.item;
import net.minecraft.block.Block;
public class ItemStack {
    private final Item item; private final int damage;
    public int stackSize=1;
    public boolean hasTagCompound() { return false; }
    public static boolean areItemStacksEqual(ItemStack a,ItemStack b) { return a==null ? b==null : b!=null && a.item==b.item && a.damage==b.damage && a.stackSize==b.stackSize; }
    public boolean isItemEqual(ItemStack other) { return other!=null && item.block==other.item.block && damage==other.damage; }
    public ItemStack copy() { ItemStack out=new ItemStack(item,stackSize,damage);return out; }
    public ItemStack(Block b, int count, int meta) { this(b,meta); stackSize=count; }
    public ItemStack(Item i) { item=i; damage=0; }
    public ItemStack(Item i,int count,int meta) { item=i; stackSize=count; damage=meta; }
    public ItemStack(Block b, int meta) { item = new Item(b); damage=meta; }
    public Item getItem() { return item; }
    public int getItemDamage() { return damage; }
}
