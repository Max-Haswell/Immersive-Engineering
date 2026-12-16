import java.util.*;import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;import blusunrize.immersiveengineering.common.IEContent;import blusunrize.immersiveengineering.common.crafting.DynamicPressPacking;import blusunrize.immersiveengineering.client.nei.DynamicPressNEI;import net.minecraft.item.*;import net.minecraft.item.crafting.*;import net.minecraft.world.World;import net.minecraftforge.oredict.*;
public class DynamicPressPackingTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static ItemStack s(Item i,int n){return new ItemStack(i,n,0);}static ItemStack m(int n){return new ItemStack(IEContent.itemMold,1,n);}
 public static void main(String[] args){
  World world=new World();Item unit=new Item(),block=new Item(),other=new Item();ItemStack one=s(unit,1),packed=s(block,1);
  List<IRecipe> recipes=CraftingManager.getInstance().recipes;recipes.add(new ShapedOreRecipe(one,packed,9));recipes.add(new ShapelessRecipes(packed,s(unit,9),1));
  MetalPressRecipe r=DynamicPressPacking.find(world,m(6),one,false);check(r!=null && r.inputSize==9 && r.output.item==block && r.energy==3200 && one.stackSize==1);
  List<MetalPressRecipe> usages=DynamicPressNEI.usages(world,one);check(usages.size()==1 && usages.get(0).inputSize==9 && usages.get(0).output.item==block && one.stackSize==1);
  check(DynamicPressNEI.usages(null,one).isEmpty() && DynamicPressNEI.usages(world,null).isEmpty());
  check(DynamicPressNEI.usages(world,packed).size()==1 && DynamicPressNEI.usages(world,packed).get(0).output.stackSize==9);
  check(DynamicPressNEI.moldUsages(world,m(6)).size()==1 && DynamicPressNEI.moldUsages(world,m(6)).get(0).output.item==block);
  check(DynamicPressNEI.moldUsages(world,m(7)).size()==1 && DynamicPressNEI.moldUsages(world,m(7)).get(0).output.item==unit);
  check(DynamicPressNEI.moldUsages(world,m(5)).isEmpty() && DynamicPressNEI.moldUsages(null,m(6)).isEmpty());
  check(DynamicPressNEI.moldUsages(world,one).isEmpty());
  check(DynamicPressNEI.results(world,packed).size()==1 && DynamicPressNEI.results(world,packed).get(0).inputSize==9);
  check(DynamicPressNEI.results(world,one).size()==1 && DynamicPressNEI.results(world,one).get(0).output.stackSize==9);
  check(DynamicPressNEI.results(null,one).isEmpty() && DynamicPressNEI.results(world,null).isEmpty());
  recipes.add(new ShapedRecipes(one,packed,4));check(DynamicPressNEI.results(world,one).size()==1);recipes.remove(recipes.size()-1);
  // Irreversible packing is found from the crafting recipe, then verified by the actual press.
  recipes.clear();recipes.add(new ShapedRecipes(one,packed,4));
  check(DynamicPressNEI.results(world,packed).size()==1 && DynamicPressNEI.results(world,packed).get(0).inputSize==4);
  check(DynamicPressNEI.results(world,one).isEmpty());
  recipes.clear();recipes.add(new ShapelessOreRecipe(one,packed,9));
  check(DynamicPressNEI.results(world,packed).size()==1 && DynamicPressNEI.results(world,packed).get(0).inputSize==9);
  recipes.clear();ShapedOreRecipe oreRecipe=new ShapedOreRecipe(one,packed,4);
  ArrayList<ItemStack> options=new ArrayList<ItemStack>();options.add(new ItemStack(unit,1,32767));options.add(one.copy());oreRecipe.ingredients[0]=options;recipes.add(oreRecipe);
  check(DynamicPressNEI.results(world,packed).size()==1 && DynamicPressNEI.results(world,packed).get(0).inputSize==4);
  recipes.clear();recipes.add(new ShapelessOreRecipe(one,packed,9));
  // A fixed press recipe shadows the dynamic packing result in both the machine and NEI.
  MetalPressRecipe shadow=new MetalPressRecipe(s(other,1),one.copy(),m(6),10).setInputSize(9);MetalPressRecipe.registered=shadow;
  check(DynamicPressNEI.results(world,packed).isEmpty() && DynamicPressNEI.moldUsages(world,m(6)).isEmpty());MetalPressRecipe.registered=null;
  recipes.clear();recipes.add(new ShapedOreRecipe(one,packed,9));recipes.add(new ShapelessRecipes(packed,s(unit,9),1));
  check(DynamicPressPacking.find(world,m(6),one,true)==null);one.stackSize=9;check(DynamicPressPacking.find(world,m(6),one,true)!=null);
  r=DynamicPressPacking.find(world,m(7),packed,true);check(r!=null && r.output.item==unit && r.output.stackSize==9 && r.inputSize==1);
  recipes.clear();check(DynamicPressNEI.results(world,one).isEmpty() && DynamicPressPacking.find(world,m(6),one,false)==null); // no stale cache
  recipes.add(new blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList(one,packed,4));one.stackSize=4;check(DynamicPressPacking.find(world,m(5),one,true)!=null);
  check(DynamicPressPacking.find(world,m(6),one,false)==null && DynamicPressPacking.find(null,m(5),one,false)==null);
  check(DynamicPressPacking.find(world,m(3),one,false)==null && DynamicPressPacking.find(world,s(other,1),one,false)==null);
  ItemStack tagged=m(5);tagged.tag=1;check(DynamicPressPacking.find(world,tagged,one,false)==null);
  one.limit=1;check(DynamicPressPacking.find(world,m(5),one,false)==null);one.limit=64;
  unit.container=true;check(DynamicPressPacking.find(world,m(5),one,false)==null);unit.container=false;
  recipes.clear();recipes.add(new ShapedRecipes(packed,s(unit,4),1));recipes.add(new ShapedRecipes(s(unit,1),s(other,1),4));
  check(DynamicPressPacking.find(world,m(7),packed,false)==null); // fails reverse
  recipes.set(1,new ShapedRecipes(s(unit,1),s(block,2),4));check(DynamicPressPacking.find(world,m(7),packed,false)==null); // no multiplication exploit
  recipes.set(1,new ShapedRecipes(s(unit,1),packed,4));check(DynamicPressPacking.find(world,m(7),packed,false)!=null);
  ItemStack taggedBlock=s(block,1);taggedBlock.tag=7;recipes.set(0,new ShapedRecipes(taggedBlock,s(unit,4),1));
  check(DynamicPressPacking.find(world,m(7),taggedBlock,false)==null); // reverse NBT differs
  recipes.set(0,new ShapedRecipes(packed,s(unit,4),1));
  recipes.add(0,new ShapedRecipes(packed,s(unit,4),1){});check(DynamicPressPacking.find(world,m(7),packed,false)==null); // unknown first match
  recipes.clear();recipes.add(new ShapedRecipes(one,packed,4){public boolean matches(net.minecraft.inventory.InventoryCrafting inv,World w){for(int i=0;i<inv.items.length;i++)inv.items[i]=s(other,1);return false;}});
  recipes.add(new ShapedRecipes(s(other,1),packed,4));check(DynamicPressPacking.find(world,m(5),one,false)==null);
  recipes.add(new ShapedRecipes(one,packed,4));check(DynamicPressPacking.find(world,m(5),one,false)==null);
  recipes.clear();final ItemStack live=one;
  recipes.add(new ShapedRecipes(one,packed,4){public boolean matches(net.minecraft.inventory.InventoryCrafting inv,World w){live.stackSize--;return false;}});
  recipes.add(new ShapedRecipes(one,packed,4));check(DynamicPressPacking.find(world,m(5),one,false)==null);one.stackSize=4;
  recipes.clear();final ItemStack changingMold=m(5);
  recipes.add(new ShapedRecipes(one,packed,4){public boolean matches(net.minecraft.inventory.InventoryCrafting inv,World w){changingMold.damage=6;return false;}});
  recipes.add(new ShapedRecipes(one,packed,4));check(DynamicPressPacking.find(world,changingMold,one,false)==null);
  recipes.clear();ShapedRecipes mutatingResult=new ShapedRecipes(one,packed,4);mutatingResult.mutateResult=true;recipes.add(mutatingResult);
  check(DynamicPressPacking.find(world,m(5),one,false)==null && one.stackSize==4);
  MetalPressRecipe prior=new MetalPressRecipe(s(other,1),one.copy(),m(5),10).setInputSize(5);MetalPressRecipe.registered=prior;
  check(DynamicPressPacking.findAfterRegistered(world,m(5),one,false)==prior && DynamicPressPacking.findAfterRegistered(world,m(5),one,true)==null);
  check(DynamicPressNEI.usages(world,one).isEmpty());
  MetalPressRecipe.registered=null;recipes.clear();
  Item limited=new Item(){public int getItemStackLimit(ItemStack stack){return stack.stackSize>=4?1:64;}};
  ItemStack small=s(limited,1);recipes.add(new ShapedRecipes(small,packed,4));
  check(DynamicPressPacking.find(world,m(5),small,false)==null && DynamicPressNEI.usages(world,small).isEmpty());
  final ItemStack[] liveInput={null};
  Item malicious=new Item(){public int getItemStackLimit(ItemStack stack){if(stack.stackSize==4 && liveInput[0]!=null)liveInput[0].damage=3;return 64;}};
  ItemStack liveSmall=s(malicious,1);liveInput[0]=liveSmall;recipes.clear();recipes.add(new ShapedRecipes(liveSmall,packed,4));
  check(DynamicPressPacking.find(world,m(5),liveSmall,false)==null && liveSmall.damage==3);


 }
}
