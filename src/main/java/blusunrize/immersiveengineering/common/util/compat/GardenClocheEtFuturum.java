package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** Sweet berries are optional in Et Futurum Requiem's configuration. */
public final class GardenClocheEtFuturum {
    private GardenClocheEtFuturum() {}
    /** Additional independent, optional EFR crops; do not place blocks in the world. */
    public static int registerExtras() {
        int count=0;
        if(single("glow_berries_item","cave_vine",new ItemStack(Blocks.stone),1,1,0)) count++;
        if(single("weeping_vines","weeping_vines",new ItemStack(Blocks.netherrack),1,0,66)) count++;
        if(single("twisting_vines","twisting_vines",new ItemStack(Blocks.netherrack),1,0,66)) count++;
        ItemStack seed=GameRegistry.findItemStack("etfuturum","bamboo",1);
        ItemStack product=GameRegistry.findItemStack("etfuturum","bamboo",2);
        Block plant=GameRegistry.findBlock("etfuturum","bamboo");
        if(valid(seed,1) && valid(product,2) && plant!=null && plant!=Blocks.air
                && addIfAbsent(seed,new ItemStack(Blocks.dirt),GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.createStackedGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{product},plant,plant,100,66),GardenClocheRecipe.RenderStyle.THIN_STACK))) count++;
        count+=registerFungi();
        return count;
    }
    /** EFR's two nether fungus variants, grown as retained mushroom-like inputs. */
    public static int registerFungi() {
        Block plant=GameRegistry.findBlock("etfuturum","nether_fungus");
        ItemStack fungus=GameRegistry.findItemStack("etfuturum","nether_fungus",1);
        if(plant==null || plant==Blocks.air || !valid(fungus,1))return 0;
        ItemStack nylium=GameRegistry.findItemStack("etfuturum","nylium",1);
        int count=0;
        for(int type=0;type<2;type++) {
            // EFR registers the shared fungus/nylium blocks when either biome is
            // enabled. The corresponding vine is registered only for that biome.
            // Avoid advertising disabled metadata variants in partially enabled packs.
            Block enabledMarker=GameRegistry.findBlock("etfuturum",type==0 ? "weeping_vines" : "twisting_vines");
            if(enabledMarker==null || enabledMarker==Blocks.air) continue;
            ItemStack seed=fungus.copy();seed.setItemDamage(type);
            ItemStack output=seed.copy();output.stackSize=2;
            if(output.getMaxStackSize()<2)continue;
            if(fungus(seed,output,plant,new ItemStack(Blocks.netherrack),type))count++;
            if(fungus(seed,output,plant,new ItemStack(Blocks.mycelium),type))count++;
            // EFR also accepts substrates that sustain vanilla tall grass.
            if(fungus(seed,output,plant,new ItemStack(Blocks.dirt),type))count++;
            if(fungus(seed,output,plant,new ItemStack(Blocks.grass),type))count++;
            if(valid(nylium,1)) {
                ItemStack soil=nylium.copy();soil.setItemDamage(type);
                if(fungus(seed,output,plant,soil,type))count++;
            }
        }
        return count;
    }
    private static boolean fungus(ItemStack seed,ItemStack output,Block plant,ItemStack soil,int type) {
        synchronized(GardenClocheRecipe.class) {
            if(GardenClocheRecipe.find(seed,soil)!=null)return false;
            GardenClocheRecipe recipe=GardenClocheRecipe.createRecipe(seed,soil,new ItemStack[]{output},plant,type);
            return GardenClocheRecipe.registerRecipe(GardenClocheRecipe.withRenderStages(recipe,type,type,1));
        }
    }
    private static boolean valid(ItemStack stack,int count) {
        return stack!=null && stack.getItem()!=null && stack.stackSize==count && stack.getMaxStackSize()>=count;
    }
    private static boolean single(String item,String block,ItemStack soil,int outputCount,int maxStage,int reset) {
        ItemStack seed=GameRegistry.findItemStack("etfuturum",item,1);
        ItemStack output=GameRegistry.findItemStack("etfuturum",item,outputCount);
        Block plant=GameRegistry.findBlock("etfuturum",block);
        if(!valid(seed,1) || !valid(output,outputCount) || plant==null || plant==Blocks.air) return false;
        GardenClocheRecipe recipe=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{output},plant,maxStage,100,reset);
        if(!"twisting_vines".equals(item)) recipe=GardenClocheRecipe.withRenderStyle(recipe,GardenClocheRecipe.RenderStyle.HANGING);
        return addIfAbsent(seed,soil,recipe);
    }
    private static boolean addIfAbsent(ItemStack seed,ItemStack soil,GardenClocheRecipe recipe) {
        synchronized(GardenClocheRecipe.class) {
            return GardenClocheRecipe.find(seed,soil)==null && GardenClocheRecipe.registerRecipe(recipe);
        }
    }
    /** EFR beetroot components can be disabled independently in other versions. */
    public static boolean registerBeetroot() {
        ItemStack seed=GameRegistry.findItemStack("etfuturum","beetroot_seeds",1);
        ItemStack output=GameRegistry.findItemStack("etfuturum","beetroot",2);
        Block crop=GameRegistry.findBlock("etfuturum","beetroots");
        if(!valid(seed,1) || !valid(output,2) || crop==null || crop==Blocks.air) return false;
        return GardenClocheRecipe.registerConcreteIfAbsent(GardenClocheRecipe.createRecipe(
                seed,new ItemStack(Blocks.dirt),new ItemStack[]{output,seed},crop,7));
    }
    public static boolean register() {
        ItemStack seed=GameRegistry.findItemStack("etfuturum","sweet_berries",1);
        ItemStack output=GameRegistry.findItemStack("etfuturum","sweet_berries",2);
        Block bush=GameRegistry.findBlock("etfuturum","sweet_berry_bush");
        if(seed==null || seed.getItem()==null || seed.stackSize!=1 || output==null || output.getItem()==null || output.stackSize!=2 || output.getMaxStackSize()<2 || bush==null || bush==Blocks.air) return false;
        return addIfAbsent(seed,new ItemStack(Blocks.dirt),GardenClocheRecipe.withRenderStyle(GardenClocheRecipe.createGrowthRecipe(seed,new ItemStack(Blocks.dirt),new ItemStack[]{output},bush,3,100,33),GardenClocheRecipe.RenderStyle.BUSH));
    }
}
