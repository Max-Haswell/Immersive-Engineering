import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusRegistryAudit;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.api.crafting.*;
import cpw.mods.fml.common.Loader;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.*;
import net.minecraft.item.crafting.*;
import net.minecraftforge.oredict.OreDictionary;
public class NexusRegistryAuditTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  Loader.loaded=false;NexusRegistryAudit.run();check(GameRegistry.calls==0 && IELogger.warn.equals(""));
  Loader.loaded=true;NexusRegistryAudit.run();check(IELogger.warn.contains("inactive"));
  IEContent.blockOres=new Block();IEContent.itemMetal=new Item();GameRegistry.copper=new Block();GameRegistry.lead=new Block();GameRegistry.ingot=new Item();
  NexusRegistryAudit.run();check(IELogger.warn.contains("Ore Dictionary"));
  OreDictionary.registerOre("oreCopper",new ItemStack(GameRegistry.copper.item,1,0));OreDictionary.registerOre("oreLead",new ItemStack(GameRegistry.lead.item,1,0));
  OreDictionary.registerOre("ingotCopper",new ItemStack(GameRegistry.ingot,1,0));OreDictionary.registerOre("ingotLead",new ItemStack(GameRegistry.ingot,1,2));
  final ItemStack stack=new ItemStack(IEContent.itemMetal,3,0);
  CraftingManager.getInstance().list.add(new IRecipe(){public ItemStack getRecipeOutput(){return stack;}});
  CraftingManager.getInstance().list.add(new IRecipe(){public ItemStack getRecipeOutput(){throw new IllegalStateException();}});
  CrusherRecipe crusher=new CrusherRecipe();crusher.output=new ItemStack(IEContent.blockOres.item,1,2);crusher.secondaryOutput=new ItemStack[]{new ItemStack(IEContent.itemMetal,1,1)};CrusherRecipe.recipeList.add(crusher);
  MetalPressRecipe press=new MetalPressRecipe();press.output=new ItemStack(IEContent.itemMetal,9,2);press.output.tagged=true;MetalPressRecipe.recipeList.put(new blusunrize.immersiveengineering.api.ComparableItemStack(new ItemStack(new Item(),1,0)),press);
  FurnaceRecipes.smelting().list.put(new ItemStack(new Item(),1,0),new ItemStack(IEContent.itemMetal,1,2));
  ExcavatorHandler.MineralMix mix=new ExcavatorHandler.MineralMix();mix.oreOutput=new ItemStack[]{new ItemStack(IEContent.blockOres.item,1,0)};ExcavatorHandler.mineralList.put(mix,1);
  NexusRegistryAudit.run();check(IELogger.info.contains("5 legacy output(s), 1 unsafe stack(s), 1 unreadable"));
  check(IELogger.warn.contains("incomplete") && stack.item==IEContent.itemMetal && stack.stackSize==3 && crusher.output.item==IEContent.blockOres.item && press.output.tagged);
 }
}
