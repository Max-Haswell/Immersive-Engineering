import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheCropSelection;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;

public class GardenClocheCropSelectionTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  ItemStack melon=new ItemStack(Items.melon_seeds), dirt=new ItemStack(Blocks.dirt), sand=new ItemStack(Blocks.sand), out=new ItemStack(Items.wheat);
  Block plant=new Block();
  GardenClocheRecipe.register(melon,sand,new ItemStack[]{out},plant,7);
  GardenClocheRecipe custom=GardenClocheRecipe.find(melon,sand);
  check(custom!=null && GardenClocheCropSelection.additional(melon,sand,false)==custom);
  check(!GardenClocheCropSelection.builtinStem(melon,false));
  check(GardenClocheCropSelection.additional(melon,dirt,true)==null && GardenClocheCropSelection.builtinStem(melon,true));
  check(!GardenClocheCropSelection.builtinStem(new ItemStack(Items.wheat_seeds),true));
  check(GardenClocheCropSelection.additional(null,sand,false)==null);
  GardenClocheRecipe.register(melon,dirt,new ItemStack[]{out},null,0);
  check(GardenClocheCropSelection.additional(melon,dirt,true)==null);
 }
}
