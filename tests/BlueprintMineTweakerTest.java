import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchIngredientPlan;
import blusunrize.immersiveengineering.common.util.compat.minetweaker.Blueprint;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.*;
import minetweaker.api.oredict.IOreDictEntry;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;
import java.util.List;
public class BlueprintMineTweakerTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Stack implements IItemStack {ItemStack v;Stack(ItemStack s){v=s;}public int getAmount(){return v.stackSize;}public ItemStack getStack(){return v;}}
 static class Ore implements IOreDictEntry {String n;Ore(String s){n=s;}public String getName(){return n;}public int getAmount(){return 1;}}
 static Stack stack(Item item,int n){return new Stack(new ItemStack(item,n));}
 public static void main(String[] args){
  Item x=new Item(), y=new Item(), product0=new Item();
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(product0,3),100)==63);
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(product0,65),100)==0);
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(product0,3),Integer.MAX_VALUE)==63);
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(product0,0),1)==0);
  Item limited=new Item(){public int getItemStackLimit(ItemStack s){return 16;}};
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(limited,3),100)==15);
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputAmount.preview(new ItemStack(limited,17),100)==0);
  java.util.ArrayList<ItemStack> either=new java.util.ArrayList<ItemStack>();either.add(new ItemStack(x));either.add(new ItemStack(y));
  BlueprintCraftingRecipe overlap=new BlueprintCraftingRecipe(new ItemStack(product0),new Object[]{either,new ItemStack(x)});
  ItemStack[] guardInv={new ItemStack(x,2),new ItemStack(y,2),null,null,null,null};
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(overlap,new ItemStack(product0,2),guardInv,guardInv));
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(overlap,new ItemStack(product0,3),guardInv,guardInv));
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(overlap,new ItemStack(x,1),guardInv,guardInv));
  ItemStack[] stale=guardInv.clone();stale[0]=new ItemStack(x,1);
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(overlap,new ItemStack(product0,2),guardInv,stale));
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(overlap,new ItemStack(product0,0),guardInv,guardInv));
  BlueprintCraftingRecipe triple=new BlueprintCraftingRecipe(new ItemStack(product0,3),new Object[]{new ItemStack(x)});
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(triple,new ItemStack(product0,2),guardInv,guardInv));
  check(blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(triple,new ItemStack(product0,6),guardInv,guardInv));
  check(!blusunrize.immersiveengineering.common.items.BlueprintOutputGuard.valid(triple,new ItemStack(product0,9),guardInv,guardInv));
  ItemStack[] input={new ItemStack(x,2),new ItemStack(y,2)};
  check(overlap.getMaxCrafted(input)==2 && input[0].stackSize==2 && input[1].stackSize==2);
  overlap.consumeInputs(input,3);check(input[0].stackSize==2 && input[1].stackSize==2);
  overlap.consumeInputs(input,2);check(input[0]==null && input[1]==null);
  check(overlap.getMaxCrafted(input)==0);
  BlueprintCraftingRecipe split=new BlueprintCraftingRecipe(new ItemStack(product0),new Object[]{new ItemStack(x,3)});
  ItemStack[] splitSlots={new ItemStack(x,2),new ItemStack(x,4)};check(split.getMaxCrafted(splitSlots)==2);
  split.consumeInputs(splitSlots,2);check(splitSlots[0]==null && splitSlots[1]==null);
  BlueprintCraftingRecipe empty=new BlueprintCraftingRecipe(new ItemStack(product0),new Object[]{new java.util.ArrayList<ItemStack>()});
  check(empty.getMaxCrafted(new ItemStack[]{new ItemStack(x)})==0 && empty.getFormattedInputs().size()==1);
  java.util.ArrayList<Object> invalidList=new java.util.ArrayList<Object>();invalidList.add(null);invalidList.add("bad");
  BlueprintCraftingRecipe invalidChoices=new BlueprintCraftingRecipe(new ItemStack(product0),new Object[]{invalidList});
  check(invalidChoices.getMaxCrafted(new ItemStack[]{new ItemStack(x)})==0 && ((java.util.List<?>)invalidChoices.getFormattedInputs().get(0)).isEmpty());
  BlueprintCraftingRecipe malformed=new BlueprintCraftingRecipe(new ItemStack(product0),new Object[]{null});
  check(malformed.getMaxCrafted(new ItemStack[]{new ItemStack(x)})==0);
  ItemStack bad=new ItemStack(x,0);check(overlap.getMaxCrafted(new ItemStack[]{bad})==0);
  ItemStack[] big={new ItemStack(x,Integer.MAX_VALUE),new ItemStack(y,Integer.MAX_VALUE)};
  check(overlap.getMaxCrafted(big)==Integer.MAX_VALUE/2); // allocator bounds total required to integer range
  overlap.consumeInputs(big,Integer.MAX_VALUE);check(big[0].stackSize==Integer.MAX_VALUE && big[1].stackSize==Integer.MAX_VALUE);
  Item iron=new Item(),copper=new Item(),product=new Item(),other=new Item();OreDictionary.getOres("copper").add(new ItemStack(copper));
  BlueprintCraftingRecipe.addRecipe("bullet",new ItemStack(product),new ItemStack(iron));
  BlueprintCraftingRecipe.addRecipe("bullet",new ItemStack(other),new ItemStack(copper));
  BlueprintCraftingRecipe.addRecipe("bullet",new ItemStack(product),new ItemStack(copper));
  BlueprintCraftingRecipe.addRecipe("electrode",new ItemStack(product),new ItemStack(iron));
  List<BlueprintCraftingRecipe> recipes=BlueprintCraftingRecipe.recipeList.get("bullet"),otherRecipes=BlueprintCraftingRecipe.recipeList.get("electrode");
  BlueprintCraftingRecipe a=recipes.get(0),b=recipes.get(1),c=recipes.get(2),d=otherRecipes.get(0);
  Stack output=stack(product,2);Blueprint.addRecipe("bullet",output,new IIngredient[]{new IngredientStack(new Ore("copper"),2),stack(iron,3)});
  check(recipes.size()==4 && MineTweakerAPI.actions.size()==1);BlueprintCraftingRecipe added=recipes.get(3);output.v.stackSize=5;
  check(added.output.stackSize==2 && added.inputs.length==3 && added.matchesRecipe(new ItemStack[]{new ItemStack(copper,2),new ItemStack(iron,3)}));
  int[] plan=AutoWorkbenchIngredientPlan.plan(added.inputs,new ItemStack[]{new ItemStack(copper,2),new ItemStack(iron,3)});check(plan!=null && plan[0]==2 && plan[1]==3);
  check(AutoWorkbenchIngredientPlan.plan(added.inputs,new ItemStack[]{new ItemStack(copper,1),new ItemStack(iron,3)})==null);
  IUndoableAction add=MineTweakerAPI.actions.get(0);add.undo();add.undo();check(recipes.size()==3);add.apply();add.apply();check(recipes.get(3)==added);
  Blueprint.addRecipe("invalid",stack(product,1),new IIngredient[]{stack(iron,1)});Blueprint.addRecipe("bullet",stack(product,1),new IIngredient[]{new Ore("missing")});
  Blueprint.addRecipe("bullet",stack(product,1),new IIngredient[]{new IngredientStack(new Ore("copper"),65)});
  OreDictionary.getOres("bad").add(null);Blueprint.addRecipe("bullet",stack(product,1),new IIngredient[]{new Ore("bad")});
  ItemStack taggedInput=new ItemStack(iron);taggedInput.stackTagCompound=new NBTTagCompound();Blueprint.addRecipe("bullet",stack(product,1),new IIngredient[]{new Stack(taggedInput)});
  check(MineTweakerAPI.actions.size()==1);
  Blueprint.removeRecipe(stack(product,1));IUndoableAction remove=MineTweakerAPI.actions.get(1);check(recipes.size()==1 && recipes.get(0)==b && otherRecipes.isEmpty());
  remove.undo();check(recipes.size()==4 && recipes.get(0)==a && recipes.get(1)==b && recipes.get(2)==c && recipes.get(3)==added && otherRecipes.get(0)==d);
  remove.apply();remove.undo();check(recipes.get(0)==a && recipes.get(3)==added);
  ItemStack tag=new ItemStack(product);tag.stackTagCompound=new NBTTagCompound();tag.stackTagCompound.setString("k","v");
  Blueprint.addRecipe("bullet",new Stack(tag),new IIngredient[]{stack(iron,1)});BlueprintCraftingRecipe tagged=recipes.get(4);
  Blueprint.removeRecipe(new Stack(tag));IUndoableAction removeTagged=MineTweakerAPI.actions.get(3);check(!recipes.contains(tagged) && recipes.contains(a));removeTagged.undo();check(recipes.get(4)==tagged);
  Blueprint.removeCategory("bullet");IUndoableAction cat=MineTweakerAPI.actions.get(4);check(recipes.isEmpty() && otherRecipes.size()==1 && BlueprintCraftingRecipe.blueprintCategories.get(0).equals("bullet"));cat.undo();check(recipes.get(4)==tagged);
  Blueprint.removeAll();IUndoableAction all=MineTweakerAPI.actions.get(5);check(recipes.isEmpty() && otherRecipes.isEmpty() && BlueprintCraftingRecipe.blueprintCategories.size()==2);
  all.undo();all.undo();check(recipes.size()==5 && recipes.get(1)==b && otherRecipes.get(0)==d);all.apply();all.undo();check(recipes.get(0)==a && recipes.get(4)==tagged);
  Blueprint.removeCategory("absent");check(MineTweakerAPI.actions.size()==6);
 }
}
