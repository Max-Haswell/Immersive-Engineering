import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheExtraUtilities;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
public class GardenClocheExtraUtilitiesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(!GardenClocheExtraUtilities.register());Block plant=new Block();Object seed=new Object();
  String key="ExtraUtilities:plant/ender_lilly";GameRegistry.items.put(key,seed);check(!GardenClocheExtraUtilities.register());
  GameRegistry.blocks.put(key,Blocks.air);check(!GardenClocheExtraUtilities.register());GameRegistry.blocks.put(key,plant);
  check(GardenClocheExtraUtilities.register());GardenClocheRecipe r=GardenClocheRecipe.find(new ItemStack(seed),new ItemStack(Blocks.end_stone));
  check(!GardenClocheExtraUtilities.register());
  check(r!=null && r.getRenderBlock()==plant && r.getMaxStage()==7 && r.getGrowthDivisor()==250 && !r.isFertilizerEffective());
  check(r.getOutputs().length==1 && r.getOutputs()[0].getItem()==Items.ender_pearl && r.getOutputs()[0].stackSize==1);
  check(GardenClocheRecipe.find(new ItemStack(seed),new ItemStack(Blocks.dirt))==null);
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(Items.ender_pearl));check(nei.arecipes.size()==1);
  ClientUtils.FONT.drawn.clear();nei.drawBackground(0);check(ClientUtils.FONT.drawn.toString().contains("noFertilizerEffect"));
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(seed));check(nei.arecipes.size()==1);
 }
}
