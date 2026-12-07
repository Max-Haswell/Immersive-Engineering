import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheSoil;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
public class GardenClocheSoilTest {
 static void check(boolean value){if(!value) throw new AssertionError();}
 public static void main(String[] args){
  ItemStack dirt=new ItemStack(Blocks.dirt,0), coarse=new ItemStack(Blocks.dirt,1), podzol=new ItemStack(Blocks.dirt,2);
  check(GardenClocheSoil.dirt(dirt) && !GardenClocheSoil.dirt(coarse) && !GardenClocheSoil.dirt(podzol));
  check(GardenClocheSoil.mushrooms(podzol) && GardenClocheSoil.mushrooms(new ItemStack(Blocks.mycelium,0)));
  check(!GardenClocheSoil.mushrooms(dirt) && !GardenClocheSoil.mushrooms(new ItemStack(Blocks.mycelium,1)));
  check(GardenClocheSoil.soulSand(new ItemStack(Blocks.soul_sand,0)) && !GardenClocheSoil.soulSand(new ItemStack(Blocks.soul_sand,1)));
  check(GardenClocheSoil.sand(new ItemStack(Blocks.sand,0)) && GardenClocheSoil.sand(new ItemStack(Blocks.sand,1)));
  check(!GardenClocheSoil.sand(new ItemStack(Blocks.sand,2)));
  Item other=new Item(), gravel=new Item();OreDictionary.ids.put(other,1);OreDictionary.ids.put(gravel,2);
  ItemStack modSand=new ItemStack(other,15);check(GardenClocheSoil.sand(modSand) && GardenClocheSoil.builtin(modSand));
  check(!GardenClocheSoil.sand(new ItemStack(gravel,0)) && !GardenClocheSoil.builtin(null));
  modSand.stackSize=0;check(!GardenClocheSoil.sand(modSand));
 }
}
