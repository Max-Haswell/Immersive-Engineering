import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheVanillaRecipes;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
public class GardenClocheCocoaTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) {
        Object dye=new Object(), log=new Object(); Block cocoaPlant=new Block();
        ItemStack beans=new ItemStack(dye,1,3,null), soil=new ItemStack(log,1,3,null);
        GardenClocheVanillaRecipes.registerCocoa(beans,soil,cocoaPlant);
        GardenClocheRecipe recipe=GardenClocheRecipe.find(beans,soil);
        check(recipe!=null && recipe.getRenderBlock()==cocoaPlant && recipe.getMaxStage()==2);
        check(recipe.getOutputs().length==1 && recipe.getOutputs()[0].stackSize==3);
        check(recipe.getOutputs()[0].getItem()==dye && recipe.getOutputs()[0].getItemDamage()==3);
        check(beans.stackSize==1 && soil.stackSize==1);
        check(GardenClocheRecipe.find(new ItemStack(dye,1,2,null),soil)==null);
        check(GardenClocheRecipe.find(beans,new ItemStack(log,1,0,null))==null);
        check(GardenClocheRecipe.find(beans,new ItemStack(log,1,3,"other"))==null);
        int count=GardenClocheRecipe.getRecipes().size();
        GardenClocheVanillaRecipes.registerCocoa(beans,soil,cocoaPlant);
        check(GardenClocheRecipe.getRecipes().size()==count && GardenClocheRecipe.find(beans,soil)==recipe);
        recipe.getOutputs()[0].stackSize=1; check(recipe.getOutputs()[0].stackSize==3);
    }
}
