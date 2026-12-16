import blusunrize.immersiveengineering.common.crafting.RecipeSpeedloaderLoad;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.inventory.InventoryCrafting;import net.minecraft.item.ItemStack;import net.minecraft.nbt.*;
public class RecipeSpeedloaderLoadTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static ItemStack round(int number){ItemStack b=new ItemStack(IEContent.itemBullet,16,2);NBTTagCompound t=new NBTTagCompound();t.custom=number;b.setTagCompound(t);return b;}
 public static void main(String[] args){
  RecipeSpeedloaderLoad recipe=new RecipeSpeedloaderLoad();InventoryCrafting grid=new InventoryCrafting(9);
  for(int i=0;i<9;i++)grid.items[i]=i==4?new ItemStack(IEContent.itemRevolver,1,1):round(i);
  NBTTagCompound loaderTag=new NBTTagCompound();loaderTag.custom=100;grid.items[4].setTagCompound(loaderTag);
  check(recipe.matches(grid,null));ItemStack result=recipe.getCraftingResult(grid);
  check(result!=grid.items[4] && result.getTagCompound()!=loaderTag && result.getTagCompound().custom==100 && result.rounds.length==8);
  for(int i=0;i<8;i++){int slot=i<4?i:i+1;check(result.rounds[i]!=grid.items[slot] && result.rounds[i].stackSize==1 && result.rounds[i].getTagCompound().custom==slot && grid.items[slot].stackSize==16);}
  check(grid.items[4].rounds==null && recipe.getRecipeSize()==9 && recipe.getRecipeOutput().getItemDamage()==1);
  NBTTagList inv=new NBTTagList();loaderTag.setTag("Inv",inv);check(recipe.matches(grid,null));
  inv.count=1;check(!recipe.matches(grid,null) && recipe.getCraftingResult(grid)==null);inv.count=0;
  loaderTag.setTag("Inv",new NBTBase());check(!recipe.matches(grid,null));loaderTag.data.remove("Inv");
  grid.items[4].stackSize=2;check(!recipe.matches(grid,null));grid.items[4].stackSize=1;
  ItemStack previous=grid.items[0];grid.items[0]=new ItemStack(IEContent.itemBullet,1,3);check(!recipe.matches(grid,null));
  grid.items[0]=null;check(!recipe.matches(grid,null));grid.items[0]=previous;
  grid.items[1].stackSize=0;check(!recipe.matches(grid,null));grid.items[1].stackSize=16;
  check(!recipe.matches(new InventoryCrafting(4),null));
 }
}
