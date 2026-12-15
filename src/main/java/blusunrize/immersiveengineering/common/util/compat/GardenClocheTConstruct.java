package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Optional 1.7.10 oreberry bushes. No TConstruct classes are linked. */
public final class GardenClocheTConstruct {
    private GardenClocheTConstruct() {}
    public static int register() {
        int count=0;
        ItemStack berries=GameRegistry.findItemStack("TConstruct","oreBerries",2);
        if(berries==null || berries.getItem()==null || berries.stackSize!=2 || berries.getMaxStackSize()<2) return 0;
        for(int group=0;group<2;group++) {
            String name=group==0?"ore.berries.one":"ore.berries.two";
            Block bush=GameRegistry.findBlock("TConstruct",name);
            ItemStack seed=GameRegistry.findItemStack("TConstruct",name,1);
            if(bush==null || bush==Blocks.air || seed==null || seed.getItem()==null || seed.stackSize!=1) continue;
            for(int type=0;type<(group==0?4:2);type++) {
                ItemStack input=seed.copy(); input.setItemDamage(type);
                ItemStack output=berries.copy(); output.setItemDamage(group*4+type);
                if(output.getMaxStackSize()<output.stackSize)continue;
                GardenClocheRecipe r=GardenClocheRecipe.createGrowthRecipe(input,new ItemStack(Blocks.dirt),new ItemStack[]{output},bush,type+12,100,66);
                r=GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.withRenderStages(r,type,type+12,4),GardenClocheRecipe.RenderStyle.BUSH);
                r=GardenClocheRecipe.withGrowthDivisor(r,2);
                r=GardenClocheRecipe.withFertilizerEffect(r,false);
                synchronized(GardenClocheRecipe.class) {
                    if(GardenClocheRecipe.find(input,new ItemStack(Blocks.dirt))==null && GardenClocheRecipe.registerRecipe(r)) count++;
                }
            }
        }
        return count;
    }
}
