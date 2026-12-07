package net.minecraft.item;
import net.minecraft.block.Block;
public class ItemStack {
    private final Item item;
    private static final java.util.Map<Integer,Item> knownItems=new java.util.HashMap<Integer,Item>();
    public int stackSize;
    public int energy;
    public net.minecraft.nbt.NBTTagCompound stackTagCompound;
    public boolean hasTagCompound() { return stackTagCompound!=null; }
    public int damage;
    public boolean isItemStackDamageable() { return getMaxDamage()>0; }
    public int getMaxDamage() { return item.getMaxDamage(); }
    public String getDisplayName() { return "potion-"+damage; }
    public int getItemDamage() { return damage; }
    public void setItemDamage(int value) { damage=value; }
    public ItemStack(Item item) { this(item, 1); }
    public ItemStack(Item item, int size, int damage) { this(item,size); this.damage=damage; }
    public ItemStack(Item item, int size) { this.item = item; this.stackSize = size; }
    public ItemStack(Block block) { this(block.item); }
    public ItemStack(Block block,int size) { this(block.item,size); }
    public ItemStack(Block block,int size,int damage) { this(block.item,size,damage); }
    public Item getItem() { return item; }
    public int getMaxStackSize() { return item.getItemStackLimit(this); }
    public boolean isItemEqual(ItemStack other) { return other != null && item == other.item && damage == other.damage; }
    public static boolean areItemStackTagsEqual(ItemStack a, ItemStack b) { return a.energy == b.energy && (a.stackTagCompound==null ? b.stackTagCompound==null : a.stackTagCompound.equals(b.stackTagCompound)); }
    public static boolean areItemStacksEqual(ItemStack a, ItemStack b) { return a==b || (a!=null && b!=null && a.stackSize==b.stackSize && a.isItemEqual(b) && areItemStackTagsEqual(a,b)); }
    public net.minecraft.nbt.NBTTagCompound writeToNBT(net.minecraft.nbt.NBTTagCompound n) { knownItems.put(System.identityHashCode(item),item); n.setInteger("item", System.identityHashCode(item)); n.setInteger("size",stackSize); n.setInteger("energy",energy); n.setInteger("damage",damage); if(stackTagCompound!=null)n.setTag("tag",stackTagCompound.copy()); return n; }
    public static ItemStack loadItemStackFromNBT(net.minecraft.nbt.NBTTagCompound n) {
        Item item=knownItems.get(n.getInteger("item")); if(item==null)return null;
        ItemStack stack=new ItemStack(item,n.getInteger("size"),n.getInteger("damage"));stack.energy=n.getInteger("energy");
        if(n.hasKey("tag",10)) stack.stackTagCompound=n.getCompoundTag("tag").copy(); return stack;
    }
    public ItemStack copy() { ItemStack copy = new ItemStack(item, stackSize); copy.energy = energy; copy.damage = damage; copy.stackTagCompound=stackTagCompound==null?null:stackTagCompound.copy(); return copy; }
    public ItemStack splitStack(int count) { ItemStack result=copy(); result.stackSize=Math.min(count,stackSize); stackSize-=result.stackSize; return result; }
}
