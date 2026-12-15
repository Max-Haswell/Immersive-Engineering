package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Optional registry-only Natura 1.7.10 crops; no world mutation or Natura classes. */
public final class GardenClocheNatura
{
    private static final String MOD="Natura";
    private GardenClocheNatura() {}
    private static ItemStack stack(String name,int count,int meta)
    {
        ItemStack value=GameRegistry.findItemStack(MOD,name,count);
        if(value==null || value.getItem()==null || value.stackSize!=count || value.getMaxStackSize()<count) return null;
        value=value.copy(); value.setItemDamage(meta);
        return value.getMaxStackSize()>=count ? value : null;
    }
    public static int register()
    {
        int count=0;
        Block crops=GameRegistry.findBlock(MOD,"N Crops");
        if(crops!=null && crops!=Blocks.air)
        {
            if(crop(crops,0,0,0,3)) count++; // barley
            if(crop(crops,1,3,4,8)) count++; // cotton
        }
        count+=berries("BerryBush","berry",new ItemStack(Blocks.dirt));
        count+=berries("NetherBerryBush","berry.nether",new ItemStack(Blocks.netherrack));
        for(int meta=0;meta<3;meta++)
        {
            if(GardenClocheMushroomCompat.register(MOD,"Glowshroom",meta,new ItemStack(Blocks.mycelium))) count++;
            if(GardenClocheMushroomCompat.register(MOD,"Glowshroom",meta,new ItemStack(Blocks.dirt,1,2))) count++;
        }
        return count;
    }
    private static boolean crop(Block plant,int seedMeta,int productMeta,int first,int last)
    {
        ItemStack seed=stack("barley.seed",1,seedMeta),product=stack("barleyFood",2,productMeta);
        if(seed==null || product==null) return false;
        GardenClocheRecipe recipe=GardenClocheRecipe.createRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{product,seed},plant,last);
        return GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.withRenderStages(recipe,first,last,1));
    }
    private static int berries(String blockName,String productName,ItemStack soil)
    {
        Block bush=GameRegistry.findBlock(MOD,blockName);
        if(bush==null || bush==Blocks.air) return 0;
        int registered=0;
        for(int meta=0;meta<4;meta++)
        {
            ItemStack seed=stack(blockName,1,meta),berry=stack(productName,1,meta);
            if(seed==null || berry==null) continue;
            // Natura resets mature bushes from metadata 12+type to 8+type.
            GardenClocheRecipe recipe=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{berry},bush,meta+12,100,66);
            if(GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.withRenderStages(recipe,meta,meta+12,4),GardenClocheRecipe.RenderStyle.BUSH))) registered++;
        }
        return registered;
    }
}
