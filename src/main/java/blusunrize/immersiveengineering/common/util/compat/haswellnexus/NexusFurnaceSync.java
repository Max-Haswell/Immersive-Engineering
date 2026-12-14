package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

/** Conservative per-metal furnace migration; other recipe managers are not touched here. */
public final class NexusFurnaceSync {
    private NexusFurnaceSync() {}
    private static boolean same(ItemStack a,ItemStack b) {
        return a!=null && b!=null && a.getItem()==b.getItem() && a.getItemDamage()==b.getItemDamage()
                && !a.hasTagCompound() && !b.hasTagCompound();
    }
    private static final class Change {
        final Map.Entry<ItemStack,ItemStack> entry; final ItemStack output;
        Change(Map.Entry<ItemStack,ItemStack> entry,ItemStack output){this.entry=entry;this.output=output;}
    }
    /** Returns 1 if this metal was synchronized, 0 if a conflict made it unsafe. */
    @SuppressWarnings("unchecked")
    public static int syncMetal(NexusStackMapping mapping,Item nexusOre,int meta) {
        if(mapping==null || nexusOre==null || IEContent.blockOres==null || IEContent.itemMetal==null || (meta!=0 && meta!=2))return 0;
        FurnaceRecipes furnace=FurnaceRecipes.smelting();
        ItemStack oldOre=new ItemStack(IEContent.blockOres,1,meta), nexusInput=new ItemStack(nexusOre,1,0);
        ItemStack original=furnace.getSmeltingResult(oldOre);
        if(original==null || original.getItem()!=IEContent.itemMetal || original.getItemDamage()!=meta)return 0;
        ItemStack desired=mapping.replacement(original);
        if(desired==null)return 0;
        float experience=furnace.func_151398_b(original);
        if(Float.isNaN(experience) || Float.isInfinite(experience) || experience<0)return 0;
        ItemStack existing=furnace.getSmeltingResult(nexusInput);
        // Never overwrite an unrelated Nexus-ore furnace recipe or change its output count.
        if(existing!=null && (!same(existing,original) && !same(existing,desired) || existing.stackSize!=original.stackSize))return 0;
        float intrinsic=desired.getItem().getSmeltingExperience(desired);
        if(intrinsic!=-1F && Float.compare(intrinsic,experience)!=0)return 0;
        List<Change> changes=new ArrayList<Change>();
        boolean targetAlreadyUsed=false;
        for(Object raw:furnace.getSmeltingList().entrySet()) {
            if(!(raw instanceof Map.Entry))return 0;
            Map.Entry<?,?> candidate=(Map.Entry<?,?>)raw;
            if(!(candidate.getKey() instanceof ItemStack) || !(candidate.getValue() instanceof ItemStack))return 0;
            Map.Entry<ItemStack,ItemStack> entry=(Map.Entry<ItemStack,ItemStack>)raw;
            ItemStack out=entry.getValue();
            if(same(out,desired))targetAlreadyUsed=true;
            if(out!=null && out.getItem()==IEContent.itemMetal && out.getItemDamage()==meta) {
                ItemStack replacement=mapping.replacement(out);
                if(replacement==null || Float.compare(furnace.func_151398_b(out),experience)!=0)return 0;
                changes.add(new Change(entry,replacement));
            }
        }
        if(targetAlreadyUsed && Float.compare(furnace.func_151398_b(desired),experience)!=0)return 0;
        // If the Nexus ore already exists as a legacy-output recipe and no target XP exists,
        // re-registering its identity key would introduce an ambiguous duplicate. Fail closed.
        if(existing!=null && same(existing,original) && !targetAlreadyUsed && intrinsic==-1F)return 0;
        for(Change change:changes)change.entry.setValue(change.output);
        if(existing==null)furnace.func_151394_a(nexusInput,desired.copy(),experience);
        return 1;
    }
}
