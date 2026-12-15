package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Registry-only mushroom adaptation. The retained input and output are the same subtype. */
final class GardenClocheMushroomCompat
{
    private GardenClocheMushroomCompat() {}
    static boolean register(String mod,String name,int metadata,ItemStack soil)
    {
        Block plant=GameRegistry.findBlock(mod,name);
        ItemStack mushroom=GameRegistry.findItemStack(mod,name,1);
        if(plant==null || plant==Blocks.air || mushroom==null || mushroom.getItem()==null
                || mushroom.stackSize!=1 || mushroom.getMaxStackSize()<2 || metadata<0 || metadata>15 || soil==null) return false;
        mushroom=mushroom.copy(); mushroom.setItemDamage(metadata);
        ItemStack output=mushroom.copy(); output.stackSize=2;
        if(output.getMaxStackSize()<output.stackSize)return false;
        GardenClocheRecipe recipe=GardenClocheRecipe.createRecipe(mushroom,soil,new ItemStack[]{output},plant,metadata);
        // Mushroom metadata is a variety, not an age; keep it fixed throughout growth.
        return GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.withRenderStages(recipe,metadata,metadata,1));
    }
}
