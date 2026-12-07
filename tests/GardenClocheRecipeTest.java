import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class GardenClocheRecipeTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Object seedType = new Object(), soilType = new Object(), fruitType = new Object();
        ItemStack seed = new ItemStack(seedType, 1, OreDictionary.WILDCARD_VALUE, null);
        ItemStack soil = new ItemStack(soilType, 1, 2, "soil");
        ItemStack fruit = new ItemStack(fruitType, 3, 0, null);
        Block plant = new Block();
        GardenClocheRecipe.register(seed, soil, new ItemStack[]{fruit}, plant, 7);
        check(GardenClocheRecipe.isSeed(new ItemStack(seedType, 1, 4, null)));
        check(!GardenClocheRecipe.isSeed(new ItemStack(seedType, 1, 4, "other")));
        check(!GardenClocheRecipe.isSoil(new ItemStack(soilType, 1, 1, "soil")));
        GardenClocheRecipe recipe = GardenClocheRecipe.find(new ItemStack(seedType,1,4,null), soil);
        check(recipe != null && recipe.getRenderBlock() == plant && recipe.getMaxStage() == 7);
        fruit.stackSize=50; check(recipe.getOutputs()[0].stackSize==3);
        ItemStack[] result = recipe.getOutputs(); result[0].stackSize=1; check(recipe.getOutputs()[0].stackSize==3);
        check(GardenClocheRecipe.find(seed, new ItemStack(soilType,1,2,"wrong")) == null);
        ItemStack emptySeed=new ItemStack(seedType,0,4,null), emptySoil=new ItemStack(soilType,0,2,"soil");
        check(!GardenClocheRecipe.isSeed(emptySeed) && !GardenClocheRecipe.isSoil(emptySoil));
        check(GardenClocheRecipe.find(emptySeed,soil)==null && GardenClocheRecipe.find(seed,emptySoil)==null);
        GardenClocheRecipe growth=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,2,0,null)},plant,7,200,50);
        check(growth.getGrowthPercent()==200 && growth.getResetPercent()==50 && recipe.getGrowthPercent()==100 && recipe.getResetPercent()==0);
        try { GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,24,0); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,100,100); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,OreDictionary.WILDCARD_VALUE,null)},plant,7); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.register(seed,soil,new ItemStack[]{new ItemStack(fruitType,0,0,null)},plant,7); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { }
    }
}
