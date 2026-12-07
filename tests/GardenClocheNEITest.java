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
  Object fertilizer=new Object();
  blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche.testFertilizer=new ItemStack(fertilizer,1,5,"fert");
  h.arecipes.clear();h.loadCraftingRecipes("ieGardenCloche");int total=h.arecipes.size();
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,20,5,"fert"));check(h.arecipes.size()==total && total>0);
  check(h.arecipes.get(0).getIngredients().size()==3 && h.arecipes.get(0).getIngredients().get(2).item.stackSize==1);
  check(h.arecipes.get(0).getIngredients().get(2).x==3 && h.arecipes.get(0).getIngredients().get(2).y==51);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,1,5,"wrong"));check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(fertilizer,0,5,"fert"));check(h.arecipes.isEmpty());
  Object wildcardSoil=new Object(), soilOutput=new Object();
  GardenClocheRecipe.register(new ItemStack(seed),new ItemStack(wildcardSoil,1,0,null),new ItemStack[]{new ItemStack(first)},new Block(),7);
  GardenClocheRecipe.register(new ItemStack(seed),new ItemStack(wildcardSoil,1,OreDictionary.WILDCARD_VALUE,null),new ItemStack[]{new ItemStack(soilOutput)},new Block(),7);
  h.arecipes.clear(); h.loadUsageRecipes(new ItemStack(wildcardSoil,1,4,null)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(1).item.getItemDamage()==4);
  h.arecipes.clear(); h.loadCraftingRecipes(new ItemStack(soilOutput)); check(h.arecipes.size()==1);
  check(h.arecipes.get(0).getIngredients().get(1).item.getItemDamage()==1);
 }
}
