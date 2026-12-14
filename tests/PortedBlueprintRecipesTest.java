import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.crafting.PortedBlueprintRecipes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class PortedBlueprintRecipesTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static ItemStack ore(String name){ItemStack stack=new ItemStack(new Item());OreDictionary.getOres(name).add(stack);return stack;}
 public static void main(String[] args) {
  Item mold=new Item(),cutter=new Item(),tube=new Item(),board=new Item(),glass=new Item();
  ItemStack steel=ore("plateSteel"),nickel=ore("plateNickel"),copper=ore("plateCopper"),glassBlock=ore("blockGlass"),red=ore("dustRedstone"),wire=ore("wireCopper");
  ItemStack tubeStack=new ItemStack(tube,1,17);OreDictionary.getOres("electronTube").add(tubeStack);
  PortedBlueprintRecipes.registerElectronics(new ItemStack(tube,3,17),new ItemStack(board,1,18),new ItemStack(glass,1,4));
  BlueprintCraftingRecipe[] components=BlueprintCraftingRecipe.findRecipes("components");
  check(components.length==2 && components[0].output.stackSize==3 && components[0].output.getItemDamage()==17);
  ItemStack[] tubeInputs={glassBlock.copy(),nickel.copy(),wire.copy(),red.copy()};
  check(components[0].getMaxCrafted(tubeInputs)==1);
  check(components[0].getMaxCrafted(new ItemStack[]{glassBlock.copy(),nickel.copy(),new ItemStack(new Item()),red.copy()})==0);
  components[0].consumeInputs(tubeInputs,1);for(ItemStack i:tubeInputs)check(i==null);
  ItemStack[] boardInputs={new ItemStack(glass,1,4),copper.copy(),new ItemStack(tube,2,17)};
  check(components[1].getMaxCrafted(boardInputs)==1 && components[1].output.getItem()==board);
  components[1].consumeInputs(boardInputs,1);for(ItemStack i:boardInputs)check(i==null);
  PortedBlueprintRecipes.registerMolds(new ItemStack(mold),new ItemStack(cutter,1,1));
  BlueprintCraftingRecipe[] recipes=BlueprintCraftingRecipe.findRecipes("molds");check(recipes.length==8);
  for(int i=0;i<8;i++) {
   check(recipes[i].output.getItem()==mold && recipes[i].output.getItemDamage()==i);
   ItemStack[] input={new ItemStack(steel.getItem(),5),new ItemStack(cutter,1,1)};
   check(recipes[i].getMaxCrafted(input)==1);recipes[i].consumeInputs(input,1);check(input[0]==null && input[1]==null);
   check(recipes[i].getMaxCrafted(new ItemStack[]{new ItemStack(steel.getItem(),4),new ItemStack(cutter,1,1)})==0);
  }
 }
}
