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
        GardenClocheRecipe prior=GardenClocheRecipe.createRecipe(flower,soil,new ItemStack[]{harvest},stem,0);
        check(GardenClocheRecipe.registerRecipe(prior));
        check(!GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,stem,top));
        check(GardenClocheRecipe.find(flower,soil)==prior && GardenClocheRecipe.removeRecipe(prior));
        check(GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,stem,top));
        check(!GardenClocheVanillaRecipes.registerChorus(flower,soil,harvest,stem,top));
        GardenClocheRecipe recipe=GardenClocheRecipe.find(flower,soil);
        check(recipe!=null && recipe.getRenderBlock()==stem && recipe.getRenderTop()==top);
        check(recipe.getOutputs().length==1 && recipe.getOutputs()[0].getItem()==fruit && recipe.getOutputs()[0].stackSize==1);
        check(GardenClocheRecipe.find(flower,new ItemStack(stone,1,1,null))==null);
        check(GardenClocheRecipe.find(new ItemStack(seed,1,5,null),soil)==null);
        harvest.stackSize=42; check(recipe.getOutputs()[0].stackSize==1);
        check(recipe.getGrowthPercent()==100 && recipe.getResetPercent()==0);
        ItemStack invalid=harvest.copy();invalid.stackSize=0;
        check(!GardenClocheVanillaRecipes.registerChorus(new ItemStack(new Object(),1,0,null),soil,invalid,stem,top));
        check(!GardenClocheVanillaRecipes.registerChorus(new ItemStack(new Object(),1,32767,null),soil,harvest,stem,top));
        Object otherSeed=new Object();ItemStack other=new ItemStack(otherSeed,1,0,null);
        GardenClocheRecipe advanced=GardenClocheRecipe.createStackedGrowthRecipe(other,soil,new ItemStack[]{new ItemStack(fruit,2,0,null)},stem,top,200,50);
        check(advanced.getGrowthPercent()==200 && advanced.getResetPercent()==50 && advanced.getRenderBlock()==stem && advanced.getRenderTop()==top);
        check(GardenClocheRecipe.find(other,soil)==null && GardenClocheRecipe.registerRecipe(advanced));
        check(GardenClocheRecipe.find(other,soil)==advanced);check(GardenClocheRecipe.removeRecipe(advanced));
        int size=GardenClocheRecipe.getRecipes().size();
        try{GardenClocheRecipe.createStackedGrowthRecipe(other,soil,new ItemStack[]{harvest},null,top,100,0);throw new AssertionError();}catch(IllegalArgumentException expected){}
        try{GardenClocheRecipe.createStackedGrowthRecipe(other,soil,new ItemStack[]{harvest},stem,top,20,0);throw new AssertionError();}catch(IllegalArgumentException expected){}
        check(GardenClocheRecipe.getRecipes().size()==size);
    }
}
