package net.minecraft.item;
public class Item {
    public static Item getItemFromBlock(net.minecraft.block.Block block) { return block.item; }
    public String getPotionEffect(ItemStack stack) { return null; }
    public int getMaxDamage() { return 0; }
    public int getItemStackLimit(ItemStack stack) { return 64; }
    public ItemStack getContainerItem(ItemStack stack) { return null; }
    public boolean hasContainerItem(ItemStack stack) { return false; }
}
