package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import net.minecraft.item.ItemStack;

/** Thermal Expansion 1.7.10 material variants, not the 1.12 Foundation item. */
public final class GardenClocheThermalFertilizers
{
    private GardenClocheThermalFertilizers() {}

    public static boolean register(ItemStack material)
    {
        if (material == null || material.getItem() == null || material.stackSize <= 0) return false;
        ItemStack phyto = material.copy();
        phyto.stackSize = 1;
        phyto.setItemDamage(516);
        ItemStack rich = material.copy();
        rich.stackSize = 1;
        rich.setItemDamage(517);
        GardenClocheFertilizer.registerExactIfAbsent(phyto, 1.5f);
        GardenClocheFertilizer.registerExactIfAbsent(rich, 1.75f);
        return true;
    }
}
