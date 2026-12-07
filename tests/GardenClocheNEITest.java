import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import java.util.List;
public class GardenClocheNEITest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  Object seed=new Object(),soil=new Object(),first=new Object(),second=new Object();
  Object extraSand=new Object();
  blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche.extraSand=extraSand;
  ItemStack s=new ItemStack(seed),d=new ItemStack(soil);
  GardenClocheRecipe.register(s,d,new ItemStack[]{new ItemStack(first),new ItemStack(second)},new Block(),7);
  GardenClocheRecipe.register(s,d,new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  // The extra recipe cannot override the built-in wheat rule.
  GardenClocheRecipe.register(new ItemStack(Items.wheat_seeds),new ItemStack(Blocks.dirt),new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  NEIGardenClocheHandler h=new NEIGardenClocheHandler();h.loadCraftingRecipes(new ItemStack(second));
  check(h.arecipes.size()==1);CachedRecipe c=h.arecipes.get(0);
  check(c.getIngredients().size()==2 && c.getResult().item.getItem()==first && c.getOtherStacks().get(0).item.getItem()==second);
  h.arecipes.clear();h.loadUsageRecipes(d);check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(s);check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");check(h.arecipes.size()==4);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(Items.wheat_seeds));check(h.arecipes.size()==3);
  List<GardenClocheRecipe> snapshot=GardenClocheRecipe.getRecipes();snapshot.clear();check(GardenClocheRecipe.getRecipes().size()==3);
  ItemStack copy=GardenClocheRecipe.getRecipes().get(0).getSeed();copy.stackSize=0;check(GardenClocheRecipe.find(s,d)!=null);
  Object wildSeed=new Object(), wildSoil=new Object(), wildOut=new Object();
  ItemStack ground=new ItemStack(wildSoil), zero=new ItemStack(wildSeed,1,0,null);
  GardenClocheRecipe.register(zero,ground,new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  GardenClocheRecipe.register(new ItemStack(wildSeed,1,OreDictionary.WILDCARD_VALUE,null),ground,new ItemStack[]{new ItemStack(wildOut)},new Block(),7);
  h.arecipes.clear(); h.loadCraftingRecipes(new ItemStack(wildOut)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()==1);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildSeed,1,7,null)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()==7);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildSeed,1,99,null)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()==99);
  h.arecipes.clear(); h.loadUsageRecipes(zero); check(h.arecipes.size()==1 && h.arecipes.get(0).getResult().item.getItem()!=wildOut);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildSeed,1,OreDictionary.WILDCARD_VALUE,null)); check(h.arecipes.size()==2);
  check(h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()!=OreDictionary.WILDCARD_VALUE && h.arecipes.get(1).getIngredients().get(0).item.getItemDamage()!=OreDictionary.WILDCARD_VALUE);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildSeed,1,OreDictionary.WILDCARD_VALUE,"different")); check(h.arecipes.isEmpty());
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(Items.wheat_seeds,1,OreDictionary.WILDCARD_VALUE,null)); check(h.arecipes.size()==3);

  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildSeed,1,7,"different")); check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(extraSand,1,27,null));check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(1).item.getItem()==extraSand && h.arecipes.get(0).getIngredients().get(1).item.getItemDamage()==27);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(Items.wheat_seeds,1,0,"custom"));check(h.arecipes.size()==3);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(Blocks.dirt,1,0,"custom"));check(h.arecipes.size()==1);
  Object taggedSeed=new Object(), taggedSoil=new Object(), taggedOutput=new Object();
  GardenClocheRecipe.register(new ItemStack(taggedSeed,1,0,"seed"),new ItemStack(taggedSoil,1,0,"soil"),new ItemStack[]{new ItemStack(taggedOutput,1,0,"result")},new Block(),7);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(taggedOutput,1,0,"wrong"));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(taggedOutput,1,0,"result"));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(taggedSeed,1,0,"wrong"));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(taggedSeed,1,0,"seed"));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(taggedOutput,0,0,"result"));check(h.arecipes.isEmpty());
  // Fluid discovery is display-only and recognizes direct liquids and Forge-registered containers.
  net.minecraftforge.fluids.Fluid nutrient=new net.minecraftforge.fluids.Fluid("nutrient"),invalidFluid=new net.minecraftforge.fluids.Fluid("invalid");
  blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer.register(nutrient,1.5f);
  net.minecraftforge.fluids.FluidStack fluid=new net.minecraftforge.fluids.FluidStack(nutrient,1000);fluid.tag="custom";
  h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");int recipesBeforeFluid=h.arecipes.size();
  h.arecipes.clear();h.loadUsageRecipes("liquid",fluid);check(h.arecipes.size()==recipesBeforeFluid && recipesBeforeFluid>0);
  fluid.amount=1;fluid.tag="changed";h.drawBackground(0);
  check(blusunrize.immersiveengineering.client.ClientUtils.drawnFluid.amount==1000 && blusunrize.immersiveengineering.client.ClientUtils.drawnFluid.tag.equals("custom"));
  codechicken.nei.recipe.GuiRecipe<Object> gui=new codechicken.nei.recipe.GuiRecipe<Object>();gui.mouse=new java.awt.Point(3,0);
  java.util.List<String> tip=h.handleTooltip(gui,new java.util.ArrayList<String>(),0);check(tip.size()==2 && tip.get(0).equals("nutrient") && tip.get(1).endsWith("×1.5"));
  gui.mouse=new java.awt.Point(19,0);check(h.handleTooltip(gui,new java.util.ArrayList<String>(),0).isEmpty());
  h.arecipes.clear();h.loadUsageRecipes("liquid",new net.minecraftforge.fluids.FluidStack(invalidFluid,1000));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes("liquid",new net.minecraftforge.fluids.FluidStack(nutrient,0));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes("liquid",new net.minecraftforge.fluids.FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER,1000));check(h.arecipes.size()==recipesBeforeFluid);
  Object fullBucket=new Object();net.minecraftforge.fluids.FluidContainerRegistry.containers.put(fullBucket,new net.minecraftforge.fluids.FluidStack(nutrient,1000));
  ItemStack bucket=new ItemStack(fullBucket,5,0,null);h.arecipes.clear();h.loadUsageRecipes(bucket);check(h.arecipes.size()==recipesBeforeFluid && bucket.stackSize==5);
  h.arecipes.clear();h.loadUsageRecipes("item",bucket);check(h.arecipes.size()==recipesBeforeFluid);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fullBucket,0,0,null));check(h.arecipes.isEmpty());
  final net.minecraftforge.fluids.FluidStack dynamicFluid=new net.minecraftforge.fluids.FluidStack(nutrient,750);
  class DynamicContainer extends net.minecraft.item.Item implements net.minecraftforge.fluids.IFluidContainerItem {
   boolean fail;
   public net.minecraftforge.fluids.FluidStack getFluid(ItemStack copy){copy.stackSize=0;if(fail)throw new RuntimeException("probe");return dynamicFluid;}
   public int getCapacity(ItemStack s){return 1000;}public int fill(ItemStack s,net.minecraftforge.fluids.FluidStack f,boolean real){throw new AssertionError();}
   public net.minecraftforge.fluids.FluidStack drain(ItemStack s,int n,boolean real){throw new AssertionError();}
  }
  DynamicContainer dynamic=new DynamicContainer();ItemStack container=new ItemStack(dynamic,3,0,"tag");
  h.arecipes.clear();h.loadUsageRecipes(container);check(h.arecipes.size()==recipesBeforeFluid && container.stackSize==3);
  dynamicFluid.amount=1;h.drawBackground(0);check(blusunrize.immersiveengineering.client.ClientUtils.drawnFluid.amount==750);
  dynamic.fail=true;h.arecipes.clear();h.loadUsageRecipes(container);check(h.arecipes.isEmpty() && container.stackSize==3);

  Object fertilizer=new Object();
  blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche.testFertilizer=new ItemStack(fertilizer,1,5,"fert");
  h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");int total=h.arecipes.size();
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,20,5,"fert"));check(h.arecipes.size()==total && total>0);
  check(h.arecipes.get(0).getIngredients().size()==3 && h.arecipes.get(0).getIngredients().get(2).item.stackSize==1);
  check(h.arecipes.get(0).getIngredients().get(2).x==3 && h.arecipes.get(0).getIngredients().get(2).y==51);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,1,5,"wrong"));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,0,5,"fert"));check(h.arecipes.isEmpty());
  Object advancedSeed=new Object(),advancedSoil=new Object(),advancedFruit=new Object();
  GardenClocheRecipe advanced=GardenClocheRecipe.createGrowthRecipe(new ItemStack(advancedSeed),new ItemStack(advancedSoil),new ItemStack[]{new ItemStack(advancedFruit)},new Block(),7,200,50);
  GardenClocheRecipe.registerRecipe(advanced);h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(advancedFruit));check(h.arecipes.size()==1);
  blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.clear();h.drawBackground(0);
  check(blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.size()==2);
  check(blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.get(0).endsWith("200%") && blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.get(1).endsWith("50%"));
  GardenClocheRecipe.removeRecipe(advanced);
  GardenClocheRecipe slow=GardenClocheRecipe.withGrowthDivisor(advanced,250);GardenClocheRecipe.registerRecipe(slow);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(advancedFruit));check(h.arecipes.size()==1);
  blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.clear();h.drawBackground(0);
  check(blusunrize.immersiveengineering.client.ClientUtils.FONT.drawn.get(0).endsWith("200% / 250"));
  GardenClocheRecipe.removeRecipe(slow);

  // A creative subtype above 15 can make a wildcard recipe discoverable by output.
  final net.minecraft.item.Item subtype=new net.minecraft.item.Item(){
   @Override public void getSubItems(net.minecraft.item.Item item,net.minecraft.creativetab.CreativeTabs tab,java.util.List list){list.add(new ItemStack(this,1,80,null));throw new RuntimeException("partially returned list");}
  };
  Object highSoil=new Object(),highResult=new Object();
  for(int i=0;i<16;i++)GardenClocheRecipe.register(new ItemStack(subtype,1,i,null),new ItemStack(highSoil),new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  GardenClocheRecipe.register(new ItemStack(subtype,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack(highSoil),new ItemStack[]{new ItemStack(highResult)},new Block(),7);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(highResult));check(h.arecipes.size()==1 && h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()==80);
  final net.minecraft.item.Item bounded=new net.minecraft.item.Item(){
   @Override public void getSubItems(net.minecraft.item.Item item,net.minecraft.creativetab.CreativeTabs tab,java.util.List list){for(int i=0;i<32;i++)list.add(new ItemStack(this,1,i,null));list.add(new ItemStack(this,1,80,null));}
  };
  Object boundSoil=new Object(),boundResult=new Object();
  for(int i=0;i<32;i++)GardenClocheRecipe.register(new ItemStack(bounded,1,i,null),new ItemStack(boundSoil),new ItemStack[]{new ItemStack(new Object())},new Block(),7);
  GardenClocheRecipe.register(new ItemStack(bounded,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack(boundSoil),new ItemStack[]{new ItemStack(boundResult)},new Block(),7);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(boundResult));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(bounded,1,80,null));check(h.arecipes.size()==1 && h.arecipes.get(0).getResult().item.getItem()==boundResult);

  // Unrelated searches must not invoke creative callbacks for every wildcard recipe.
  final int[] calls={0};
  net.minecraft.item.Item costly=new net.minecraft.item.Item(){
   @Override public void getSubItems(net.minecraft.item.Item item,net.minecraft.creativetab.CreativeTabs tab,java.util.List list){calls[0]++;list.add(new ItemStack(this,1,51,null));}
  };
  Object costlySoil=new Object(),costlyOutput=new Object();
  GardenClocheRecipe.register(new ItemStack(costly,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack(costlySoil),new ItemStack[]{new ItemStack(costlyOutput)},new Block(),7);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(new Object()));check(calls[0]==0);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(new Object()));check(calls[0]==0);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(costlyOutput));check(calls[0]==1 && h.arecipes.size()==1);
  calls[0]=0;h.arecipes.clear();h.loadUsageRecipes(new ItemStack(costly,1,99,null));check(calls[0]==1 && h.arecipes.size()==1 && h.arecipes.get(0).getIngredients().get(0).item.getItemDamage()==99);
  Object costlySoil2=new Object(),costlyOutput2=new Object();
  GardenClocheRecipe.register(new ItemStack(costly,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack(costlySoil2),new ItemStack[]{new ItemStack(costlyOutput2)},new Block(),7);
  calls[0]=0;h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");check(calls[0]==1);
  calls[0]=0;h.arecipes.clear();h.loadUsageRecipes(new ItemStack(costly,1,99,null));check(calls[0]==1 && h.arecipes.size()==2);

  Object oreSeed=new Object(),oreFruit=new Object();
  GardenClocheRecipe ore=GardenClocheRecipe.createOreSoilGrowthRecipe(new ItemStack(oreSeed),"neiSoil",new ItemStack[]{new ItemStack(oreFruit)},new Block(),7,150,20);
  GardenClocheRecipe.registerRecipe(ore);
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(oreFruit));check(h.arecipes.isEmpty());
  for(int i=0;i<33;i++)OreDictionary.registerOre("neiSoil",new ItemStack(new Object(),1,i,null));
  Object beyond=new Object();OreDictionary.registerOre("neiSoil",new ItemStack(beyond,1,7,null));
  h.arecipes.clear();h.loadCraftingRecipes(new ItemStack(oreFruit));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(beyond,1,7,"different"));check(h.arecipes.size()==1 && h.arecipes.get(0).getResult().item.getItem()==oreFruit);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(beyond,1,8,null));check(h.arecipes.isEmpty());
  GardenClocheRecipe.removeRecipe(ore);
  Object wildcardSoil=new Object(), soilOutput=new Object();
  GardenClocheRecipe.register(new ItemStack(seed),new ItemStack(wildcardSoil,1,0,null),new ItemStack[]{new ItemStack(first)},new Block(),7);
  GardenClocheRecipe.register(new ItemStack(seed),new ItemStack(wildcardSoil,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack[]{new ItemStack(soilOutput)},new Block(),7);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildcardSoil,1,4,null)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(1).item.getItemDamage()==4);
  h.arecipes.clear(); h.loadCraftingRecipes(new ItemStack(soilOutput)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(1).item.getItemDamage()==1);
 }
}
