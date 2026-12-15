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
        Object replacementType=new Object();
        ItemStack from=new ItemStack(fruitType,1,0,null), to=new ItemStack(replacementType,1,4,null);
        check(GardenClocheRecipe.replaceOutputsExact(from,new ItemStack(replacementType,1,4,"tag"))==0);
        ItemStack.limitedItem=replacementType;
        check(GardenClocheRecipe.replaceOutputsExact(from,to)==0 && recipe.getOutputs()[0].getItem()==fruitType);
        ItemStack.limitedItem=null;
        check(GardenClocheRecipe.replaceOutputsExact(from,to)==1 && recipe.getOutputs()[0].getItem()==replacementType && recipe.getOutputs()[0].getItemDamage()==4 && recipe.getOutputs()[0].stackSize==3);
        check(GardenClocheRecipe.replaceOutputsExact(to,from)==1 && recipe.getOutputs()[0].stackSize==3);
        check(GardenClocheRecipe.find(seed, new ItemStack(soilType,1,2,"wrong")) == null);
        ItemStack emptySeed=new ItemStack(seedType,0,4,null), emptySoil=new ItemStack(soilType,0,2,"soil");
        check(!GardenClocheRecipe.isSeed(emptySeed) && !GardenClocheRecipe.isSoil(emptySoil));
        check(GardenClocheRecipe.find(emptySeed,soil)==null && GardenClocheRecipe.find(seed,emptySoil)==null);
        GardenClocheRecipe growth=GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,2,0,null)},plant,7,200,50);
        check(growth.getGrowthPercent()==200 && growth.getResetPercent()==50 && recipe.getGrowthPercent()==100 && recipe.getResetPercent()==0);
        GardenClocheRecipe slow=GardenClocheRecipe.withGrowthDivisor(growth,250);
        check(growth.getGrowthDivisor()==1 && slow.getGrowthDivisor()==250 && slow.getGrowthPercent()==200 && slow.getResetPercent()==50);
        GardenClocheRecipe inert=GardenClocheRecipe.withFertilizerEffect(slow,false);
        check(!inert.isFertilizerEffective() && slow.isFertilizerEffective() && inert.getGrowthDivisor()==250);
        check(!GardenClocheRecipe.withGrowthDivisor(inert,5).isFertilizerEffective());
        check(GardenClocheRecipe.withFertilizerEffect(inert,true).isFertilizerEffective());

        check(growth.getRenderStyle()==GardenClocheRecipe.RenderStyle.CROSS);
        GardenClocheRecipe bush=GardenClocheRecipe.withRenderStyle(growth,GardenClocheRecipe.RenderStyle.BUSH);
        check(bush.getRenderStyle()==GardenClocheRecipe.RenderStyle.BUSH && growth.getRenderStyle()==GardenClocheRecipe.RenderStyle.CROSS);
        bush=GardenClocheRecipe.withRenderStages(GardenClocheRecipe.withGrowthDivisor(GardenClocheRecipe.withFertilizerEffect(bush,false),3),1,7,2);
        check(bush.getRenderStyle()==GardenClocheRecipe.RenderStyle.BUSH && bush.getRenderStage(0)==1 && bush.getRenderStage(1)==7 && bush.getGrowthDivisor()==3 && !bush.isFertilizerEffective());
        try { GardenClocheRecipe.withRenderStyle(growth,GardenClocheRecipe.RenderStyle.THIN_STACK);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.withRenderStyle(growth,null);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        check(slow.getSeed()!=seed && slow.getRenderBlock()==plant);
        try { GardenClocheRecipe.withGrowthDivisor(growth,0);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.withGrowthDivisor(growth,1001);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,24,0); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createGrowthRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,100,100); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createRecipe(seed,soil,new ItemStack[]{new ItemStack(fruitType,1,OreDictionary.WILDCARD_VALUE,null)},plant,7); throw new AssertionError(); } catch(IllegalArgumentException expected){}
        Object oreSeed=new Object(), oreA=new Object(), oreB=new Object();
        GardenClocheRecipe ore=GardenClocheRecipe.createOreSoilGrowthRecipe(new ItemStack(oreSeed,1,0,null),"testSoil",new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,150,25);
        check(ore.getSoil()==null && ore.getSoilOre().equals("testSoil") && ore.getSoilExamples().isEmpty());
        GardenClocheRecipe.registerRecipe(ore);
        ItemStack a=new ItemStack(oreA,1,3,"tag"), b=new ItemStack(oreB,1,10,null);
        check(!ore.matchesSoil(a));
        OreDictionary.registerOre("testSoil",new ItemStack(oreA,1,3,null));
        OreDictionary.registerOre("testSoil",new ItemStack(oreB,1,OreDictionary.WILDCARD_VALUE,null));
        check(ore.matchesSoil(a) && ore.matchesSoil(b) && !ore.matchesSoil(new ItemStack(oreA,1,4,null)));
        check(GardenClocheRecipe.isSoil(a) && GardenClocheRecipe.find(new ItemStack(oreSeed,1,0,null),a)==ore);
        GardenClocheRecipe overlap=GardenClocheRecipe.createRecipe(new ItemStack(oreSeed,1,0,null),a,new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7);
        GardenClocheRecipe.registerRecipe(overlap);check(GardenClocheRecipe.find(new ItemStack(oreSeed,1,0,null),a)==ore);
        GardenClocheRecipe.removeRecipe(ore);check(GardenClocheRecipe.find(new ItemStack(oreSeed,1,0,null),a)==overlap);
        GardenClocheRecipe.removeRecipe(overlap);GardenClocheRecipe.registerRecipe(ore);

        check(ore.getSoilExamples().size()==2);ore.getSoilExamples().get(0).stackSize=0;check(ore.getSoilExamples().get(0).stackSize==1);
        GardenClocheRecipe stackedOre=GardenClocheRecipe.createOreSoilStackedGrowthRecipe(new ItemStack(oreSeed,1,0,null),"testSoil",new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,new Block(),100,0);
        check(stackedOre.matchesSoil(a) && stackedOre.getRenderTop()!=null);
        check(stackedOre.getRenderStyle()==GardenClocheRecipe.RenderStyle.STACKED);
        check(GardenClocheRecipe.withGrowthDivisor(GardenClocheRecipe.withRenderStyle(stackedOre,GardenClocheRecipe.RenderStyle.THIN_STACK),2).getRenderStyle()==GardenClocheRecipe.RenderStyle.THIN_STACK);
        try { GardenClocheRecipe.withRenderStyle(stackedOre,GardenClocheRecipe.RenderStyle.BUSH);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        try { GardenClocheRecipe.createOreSoilGrowthRecipe(seed," ",new ItemStack[]{new ItemStack(fruitType,1,0,null)},plant,7,100,0);throw new AssertionError(); } catch(IllegalArgumentException expected){}
        GardenClocheRecipe.removeRecipe(ore);check(GardenClocheRecipe.find(new ItemStack(oreSeed,1,0,null),a)==null);
        try { GardenClocheRecipe.register(seed,soil,new ItemStack[]{new ItemStack(fruitType,0,0,null)},plant,7); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { }
    }
}
