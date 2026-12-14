import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.crafting.PortedPressPackingRecipes;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.init.*;import net.minecraft.item.ItemStack;
public class PressPackingRecipesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void recipe(int mold,ItemStack input,int required,ItemStack output){
  MetalPressRecipe r=MetalPressRecipe.findRecipe(new ItemStack(IEContent.itemMold,1,mold),input,false);
  check(r!=null && r.inputSize==required && r.energy==3200 && r.output.item==output.item && r.output.damage==output.damage && r.output.stackSize==output.stackSize);
  if(required>1){input.stackSize=required-1;check(MetalPressRecipe.findRecipe(new ItemStack(IEContent.itemMold,1,mold),input,true)==null);input.stackSize=required;check(MetalPressRecipe.findRecipe(new ItemStack(IEContent.itemMold,1,mold),input,true)==r);}
 }
 public static void main(String[]args){
  MetalPressRecipe.recipeList.clear();check(PortedPressPackingRecipes.register()==54);
  Object[] items={Items.iron_ingot,Items.gold_ingot,Items.diamond,Items.emerald,Items.redstone,Items.coal};
  Object[] blocks={Blocks.iron_block,Blocks.gold_block,Blocks.diamond_block,Blocks.emerald_block,Blocks.redstone_block,Blocks.coal_block};
  for(int i=0;i<items.length;i++){recipe(6,new ItemStack(items[i]),9,new ItemStack(blocks[i]));recipe(7,new ItemStack(blocks[i]),1,new ItemStack(items[i],9,0));}
  recipe(6,new ItemStack(Items.dye,1,4),9,new ItemStack(Blocks.lapis_block));recipe(7,new ItemStack(Blocks.lapis_block),1,new ItemStack(Items.dye,9,4));
  Object[] four={Items.glowstone_dust,Items.clay_ball,Items.snowball,Items.brick,Items.netherbrick,Items.quartz,Blocks.sand};
  Object[] outputs={Blocks.glowstone,Blocks.clay,Blocks.snow,Blocks.brick_block,Blocks.nether_brick,Blocks.quartz_block,Blocks.sandstone};
  for(int i=0;i<four.length;i++)recipe(5,new ItemStack(four[i]),4,new ItemStack(outputs[i]));
  for(int wood=0;wood<6;wood++)recipe(5,new ItemStack(Blocks.planks,1,wood),4,new ItemStack(Blocks.crafting_table));
  recipe(5,new ItemStack(Items.string),4,new ItemStack(Blocks.wool));
  recipe(5,new ItemStack(Blocks.stone),4,new ItemStack(Blocks.stonebrick,4,0));
  recipe(5,new ItemStack(Blocks.sandstone),4,new ItemStack(Blocks.sandstone,4,2));
  recipe(7,new ItemStack(Blocks.melon_block),1,new ItemStack(Items.melon,9,0));
  recipe(6,new ItemStack(Items.melon),9,new ItemStack(Blocks.melon_block));
  recipe(6,new ItemStack(Items.wheat),9,new ItemStack(Blocks.hay_block));recipe(7,new ItemStack(Blocks.hay_block),1,new ItemStack(Items.wheat,9,0));
  recipe(6,new ItemStack(Items.gold_nugget),9,new ItemStack(Items.gold_ingot));recipe(7,new ItemStack(Items.gold_ingot),1,new ItemStack(Items.gold_nugget,9,0));
  for(int meta=0;meta<8;meta++){
   recipe(6,new ItemStack(IEContent.itemMetal,1,meta),9,new ItemStack(IEContent.blockStorage,1,meta));
   recipe(7,new ItemStack(IEContent.blockStorage,1,meta),1,new ItemStack(IEContent.itemMetal,9,meta));
  }
  recipe(6,new ItemStack(IEContent.itemMaterial,1,6),9,new ItemStack(IEContent.blockStoneDecoration,1,3));
  recipe(7,new ItemStack(IEContent.blockStoneDecoration,1,3),1,new ItemStack(IEContent.itemMaterial,9,6));
  check(MetalPressRecipe.findRecipe(new ItemStack(IEContent.itemMold,1,6),new ItemStack(Items.coal,1,1),false)==null);
  check(PortedPressPackingRecipes.register()==0);
  MetalPressRecipe.recipeList.clear();ItemStack iron=new ItemStack(Items.iron_ingot),mold=new ItemStack(IEContent.itemMold,1,6);
  MetalPressRecipe existing=MetalPressRecipe.addRecipe(new ItemStack(new Object()),iron,mold,10);
  check(PortedPressPackingRecipes.register()==53 && MetalPressRecipe.findRecipe(mold,iron,false)==existing);
 }
}
