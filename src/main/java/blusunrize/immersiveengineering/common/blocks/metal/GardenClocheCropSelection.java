package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Keeps crop rendering and stem growth aligned with the machine's recipe priority. */
public final class GardenClocheCropSelection
{
    private GardenClocheCropSelection() {}
    public static GardenClocheRecipe additional(ItemStack seed, ItemStack soil, boolean builtin)
    { return builtin ? null : GardenClocheRecipe.find(seed,soil); }
    public static boolean builtinStem(ItemStack seed, boolean builtin)
    { return builtin && seed!=null && (seed.getItem()==Items.pumpkin_seeds || seed.getItem()==Items.melon_seeds); }
}
