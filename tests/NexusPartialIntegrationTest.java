import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusRecyclingSync;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusRegistryAudit;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.ComparableItemStack;
import blusunrize.immersiveengineering.api.crafting.*;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import cpw.mods.fml.common.Loader;import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;import net.minecraft.item.*;import net.minecraft.item.crafting.*;import net.minecraftforge.oredict.*;
public class NexusPartialIntegrationTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  IEContent.blockOres=new Block();IEContent.itemMetal=new Item();GameRegistry.copper=new Block();GameRegistry.lead=new Block();GameRegistry.ingot=new Item();
  OreDictionary.registerOre("oreCopper",new ItemStack(GameRegistry.copper.item,1,0));OreDictionary.registerOre("oreLead",new ItemStack(GameRegistry.lead.item,1,0));
  OreDictionary.registerOre("ingotCopper",new ItemStack(GameRegistry.ingot,1,0));OreDictionary.registerOre("ingotLead",new ItemStack(GameRegistry.ingot,1,2));
  FurnaceRecipes f=FurnaceRecipes.smelting();
  f.func_151394_a(new ItemStack(IEContent.blockOres,1,0),new ItemStack(IEContent.itemMetal,1,0),.3f);
  f.func_151394_a(new ItemStack(IEContent.blockOres,1,2),new ItemStack(IEContent.itemMetal,1,2),.7f);
  f.func_151394_a(new ItemStack(IEContent.itemMetal,1,10),new ItemStack(IEContent.itemMetal,1,0),.3f);
  f.func_151394_a(new ItemStack(IEContent.itemMetal,1,12),new ItemStack(IEContent.itemMetal,1,2),.7f);
  ArcFurnaceRecipe arc=new ArcFurnaceRecipe(new ItemStack(IEContent.itemMetal,2,0),"oreCopper",new ItemStack(new Item(),1,0),200,512);ArcFurnaceRecipe.recipeList.add(arc);
  ShapelessOreRecipe craft=new ShapelessOreRecipe(new ItemStack(IEContent.itemMetal,9,2),new ItemStack(new Item(),1,0));CraftingManager.getInstance().list.add(craft);
  Item mold=new Item();ComparableItemStack key=new ComparableItemStack(new ItemStack(mold,1,7));
  MetalPressRecipe press=new MetalPressRecipe(new ItemStack(IEContent.itemMetal,9,0),new ItemStack(new Item(),1,0),key.stack,3200);MetalPressRecipe.recipeList.put(key,press);
  IEApi.oreOutputPreference.put("oreCopper",new ItemStack(IEContent.blockOres,1,0));
  GardenClocheRecipe crop=new GardenClocheRecipe();crop.outputs=new ItemStack[]{new ItemStack(IEContent.itemMetal,2,2)};GardenClocheRecipe.recipes.add(crop);
  BlueprintCraftingRecipe blueprint=new BlueprintCraftingRecipe(new ItemStack(IEContent.itemMetal,1,0),new Object[]{new ItemStack(new Item(),1,0)});BlueprintCraftingRecipe.recipeList.put("components",blueprint);
  CokeOvenRecipe coke=new CokeOvenRecipe(new ItemStack(IEContent.itemMetal,1,2),new ItemStack(new Item(),1,0),200,42);CokeOvenRecipe.recipeList.add(coke);
  ItemStack beforeNexus=new ItemStack(IEContent.itemMetal,1,0);check(NexusRecyclingSync.output(beforeNexus)==beforeNexus);
  MixerRecipe mixer=new MixerRecipe(new ItemStack(IEContent.itemMetal,3,2));MixerRecipe.recipes.add(mixer);
  Loader.loaded=false;NexusRegistryAudit.run();check(mixer.getIngredients()[0] instanceof ItemStack);
  check(f.getSmeltingResult(new ItemStack(IEContent.blockOres,1,0)).item==IEContent.itemMetal && ArcFurnaceRecipe.recipeList.get(0)==arc && craft.getRecipeOutput().item==IEContent.itemMetal && MetalPressRecipe.recipeList.get(key).get(0)==press);
  Loader.loaded=true;NexusRegistryAudit.run();
  check(f.getSmeltingResult(new ItemStack(IEContent.blockOres,1,0)).item==GameRegistry.ingot && f.getSmeltingResult(new ItemStack(IEContent.itemMetal,1,12)).meta==2);
  check(f.getSmeltingResult(new ItemStack(GameRegistry.copper,1,0)).item==GameRegistry.ingot && f.getSmeltingResult(new ItemStack(GameRegistry.lead,1,0)).meta==2);
  check(ArcFurnaceRecipe.recipeList.get(0).output.item==GameRegistry.ingot && ArcFurnaceRecipe.recipeList.get(0).output.stackSize==2);
  check(craft.getRecipeOutput().item==GameRegistry.ingot && craft.getRecipeOutput().meta==2 && MetalPressRecipe.recipeList.get(key).get(0).output.item==GameRegistry.ingot);
  check(IEApi.oreOutputPreference.get("oreCopper").item==GameRegistry.copper.item && ExcavatorHandler.recalculations==1);
  ItemStack recycle=NexusRecyclingSync.output(new ItemStack(IEContent.itemMetal,2,0));check(recycle.item==GameRegistry.ingot && recycle.stackSize==2 && recycle.meta==0);
  ItemStack nonTarget=new ItemStack(IEContent.itemMetal,1,1);check(NexusRecyclingSync.output(nonTarget)==nonTarget);
  ItemStack taggedRecycle=new ItemStack(IEContent.itemMetal,1,2);taggedRecycle.tagged=true;check(NexusRecyclingSync.output(taggedRecycle)==taggedRecycle);
  check(crop.outputs[0].item==GameRegistry.ingot && crop.outputs[0].meta==2 && crop.outputs[0].stackSize==2);
  check(mixer.getIngredients()[0] instanceof java.util.ArrayList && ((ItemStack)((java.util.ArrayList<?>)mixer.getIngredients()[0]).get(1)).item==GameRegistry.ingot && ((ItemStack)((java.util.ArrayList<?>)mixer.getIngredients()[0]).get(1)).stackSize==3);
  check(BlueprintCraftingRecipe.recipeList.get("components").get(0).output.item==GameRegistry.ingot && CokeOvenRecipe.recipeList.get(0).output.item==GameRegistry.ingot);
  Loader.loaded=false;NexusRegistryAudit.run();ItemStack afterUnload=new ItemStack(IEContent.itemMetal,1,0);check(NexusRecyclingSync.output(afterUnload)==afterUnload);
 }
}
