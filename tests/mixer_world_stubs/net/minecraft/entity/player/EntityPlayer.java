package net.minecraft.entity.player;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
    public boolean edit = true;
    public ItemStack getHeldItem() { return null; }
    public boolean canPlayerEdit(int x,int y,int z,int side,ItemStack held) { return edit; }
}
