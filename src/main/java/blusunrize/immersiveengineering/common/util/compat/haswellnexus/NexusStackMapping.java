package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Exact identities only; constructing this object does not alter any registry. */
public final class NexusStackMapping {
    private final Item oldOre, oldIngot, copperOre, leadOre, ingot;
    public NexusStackMapping(Item oldOre,Item oldIngot,Item copperOre,Item leadOre,Item ingot) {
        if(oldOre==null || oldIngot==null || copperOre==null || leadOre==null || ingot==null
                || oldOre==oldIngot || copperOre==leadOre || ingot==copperOre || ingot==leadOre
                || oldOre==copperOre || oldOre==leadOre || oldOre==ingot
                || oldIngot==copperOre || oldIngot==leadOre || oldIngot==ingot)
            throw new IllegalArgumentException("Missing or overlapping Nexus registry identities");
        this.oldOre=oldOre;this.oldIngot=oldIngot;this.copperOre=copperOre;this.leadOre=leadOre;this.ingot=ingot;
    }
    /** Includes tagged stacks, so an unsafe conversion cannot be mistaken for a clear audit. */
    public boolean isSource(ItemStack stack) {
        return stack!=null && (stack.getItem()==oldOre || stack.getItem()==oldIngot)
                && (stack.getItemDamage()==0 || stack.getItemDamage()==2);
    }
    /** Returns a new stack only when metadata, count and NBT can be safely preserved. */
    public ItemStack replacement(ItemStack source) {
        if(!isSource(source) || source.stackSize<=0 || source.hasTagCompound())return null;
        int meta=source.getItemDamage();
        Item target=source.getItem()==oldIngot?ingot:(meta==0?copperOre:leadOre);
        ItemStack result=new ItemStack(target,source.stackSize,source.getItem()==oldIngot?meta:0);
        return result.stackSize<=result.getMaxStackSize()?result:null;
    }
}
