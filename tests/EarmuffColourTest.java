import blusunrize.immersiveengineering.common.items.EarmuffColour;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.crafting.RecipeEarmuffColour;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.item.ItemStack;import net.minecraft.item.Item;
import net.minecraft.inventory.InventoryCrafting;import net.minecraft.entity.passive.EntitySheep;
public class EarmuffColourTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(EarmuffColour.mix(0xffffff,new int[]{0})==0x7f7f7f);
  check(EarmuffColour.mix(0xff0000,new int[]{0x0000ff})==0xff00ff);
  check(EarmuffColour.mix(0,new int[]{0})==0);
  EntitySheep.fleeceColorTable[15]=new float[]{0,0,0};
  EntitySheep.fleeceColorTable[14]=new float[]{1,0,0};
  RecipeEarmuffColour recipe=new RecipeEarmuffColour();InventoryCrafting grid=new InventoryCrafting(9);
  ItemStack ear=new ItemStack(ItemEarmuffs.instance,1,0);ear.nbt.put("custom",42);grid.items[0]=ear;grid.items[1]=new ItemStack(Utils.dye,8,0);
  check(recipe.matches(grid,null));ItemStack out=recipe.getCraftingResult(grid);
  check(out!=ear && EarmuffColour.get(out)==0x7f7f7f && out.nbt.get("custom")==42 && EarmuffColour.get(ear)==0xffffff && grid.items[1].stackSize==8);
  grid.items[0]=out;grid.items[1]=new ItemStack(Utils.dye,1,1);int expected=EarmuffColour.mix(0x7f7f7f,new int[]{0xff0000});
  check(EarmuffColour.get(recipe.getCraftingResult(grid))==expected);
  grid.items[2]=new ItemStack(Utils.dye,1,0);ItemStack multi=recipe.getCraftingResult(grid);
  check(multi!=null && EarmuffColour.get(multi)==EarmuffColour.mix(0x7f7f7f,new int[]{0xff0000,0}));
  grid.items[2]=new ItemStack(ItemEarmuffs.instance,1,0);check(!recipe.matches(grid,null));grid.items[2]=null;
  grid.items[1]=new ItemStack(Utils.dye,1,16);check(!recipe.matches(grid,null));
  grid.items[1]=new ItemStack(new Item(),1,0);check(!recipe.matches(grid,null));grid.items[1]=null;check(!recipe.matches(grid,null));
  check(recipe.getCraftingResult(new InventoryCrafting(10))==null && recipe.getRecipeOutput()==null);
 }
}
