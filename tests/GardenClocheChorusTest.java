import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheVanillaRecipes;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public final class GardenClocheChorusTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Object seed=new Object(), stone=new Object(), fruit=new Object();
        ItemStack flower=new ItemStack(seed,1,0,null), soil=new ItemStack(stone,1,0,null), harvest=new ItemStack(fruit,1,0,null);
        Block stem=new Block(), top=new Block();
        check(!GardenClocheVanillaRecipes.registerChorus(flower,soil,null,stem,top));
        check(!GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,null,top));
        check(!GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,stem,null));
        check(GardenClocheRecipe.find(flower,soil)==null);
        check(GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,stem,top));
        GardenClocheRecipe recipe=GardenClocheRecipe.find(flower,soil);
        check(recipe!=null && recipe.getRenderBlock()==stem && recipe.getRenderTop()==top);
        check(recipe.getOutputs().length==1 && recipe.getOutputs()[0].getItem()==fruit && recipe.getOutputs()[0].stackSize==1);
        check(GardenClocheRecipe.find(flower,new ItemStack(stone,1,1,null))==null);
        check(GardenClocheRecipe.find(new ItemStack(seed,1,5,null),soil)==null);
        harvest.stackSize=42; check(recipe.getOutputs()[0].stackSize==1);
    }
}
