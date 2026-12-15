package net.minecraft.item;
public class ItemStack {
    private final Object item;
    private int damage;
    private final String tag;
    public int stackSize;
    public ItemStack(Object item) { this(item,1,0,null); }
    public ItemStack(Object item,int count) { this(item,count,0,null); }
    public ItemStack(Object item,int count,int damage) { this(item,count,damage,null); }
    public ItemStack(Object item, int count, int damage, String tag) { this.item=item; this.stackSize=count; this.damage=damage; this.tag=tag; }
    public Object getItem() { return item; }
    public int getItemDamage() { return damage; }
    public void setItemDamage(int value) { damage=value; }
    public int getMaxStackSize() { return item instanceof Item ? ((Item)item).getItemStackLimit(this) : 64; }
    public ItemStack copy() { return new ItemStack(item,stackSize,damage,tag); }
    public static boolean areItemStackTagsEqual(ItemStack a, ItemStack b) { return java.util.Objects.equals(a.tag,b.tag); }
}
