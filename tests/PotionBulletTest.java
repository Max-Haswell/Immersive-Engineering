import blusunrize.immersiveengineering.client.nei.NEIPotionBulletHandler;
import blusunrize.immersiveengineering.common.crafting.RecipePotionBullets;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.*;import net.minecraft.init.Items;import net.minecraft.inventory.InventoryCrafting;import net.minecraft.nbt.*;
import net.minecraftforge.oredict.OreDictionary;

public class PotionBulletTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  RecipePotionBullets recipe=new RecipePotionBullets();
  ItemStack bullet=new ItemStack(IEContent.itemBullet,16,10),pot=new ItemStack(Items.potionitem,1,16389);
  NBTTagCompound a=new NBTTagCompound();a.custom=42;bullet.setTagCompound(a);
  NBTTagCompound b=new NBTTagCompound();b.custom=17;pot.setTagCompound(b);
  InventoryCrafting grid=new InventoryCrafting(9);grid.items[1]=bullet;grid.items[8]=pot;
  check(recipe.matches(grid,null));ItemStack out=recipe.getCraftingResult(grid);
  ItemStack saved=ItemNBTHelper.getItemStack(out,"potion");
  check(out.stackSize==1 && out.getTagCompound().custom==42 && saved.stackSize==1 && saved.damage==16389 && saved.getTagCompound().custom==17);
  check(bullet.stackSize==16 && !ItemNBTHelper.hasKey(bullet,"potion") && pot.getTagCompound().custom==17);
  grid.items[0]=new ItemStack(new Item(),1,0);check(!recipe.matches(grid,null) && recipe.getCraftingResult(grid)==null);grid.items[0]=null;
  pot.stackSize=8;ItemStack stacked=recipe.getCraftingResult(grid);
  check(stacked!=null && ItemNBTHelper.getItemStack(stacked,"potion").stackSize==1 && pot.stackSize==8);
  pot.stackSize=65;check(!recipe.matches(grid,null));
  pot.stackSize=0;check(!recipe.matches(grid,null) && recipe.getCraftingResult(grid)==null);pot.stackSize=1;
  grid.items[7]=new ItemStack(Items.potionitem,1,0);check(!recipe.matches(grid,null));grid.items[7]=null;
  ItemStack replacement=new ItemStack(Items.potionitem,1,0);ItemStack refilled=RecipePotionBullets.create(out,replacement);
  check(ItemNBTHelper.getItemStack(refilled,"potion").damage==0 && ItemNBTHelper.getItemStack(out,"potion").damage==16389);
  check(RecipePotionBullets.create(bullet,new ItemStack(Items.potionitem,1,32767))==null);
  check(recipe.getCraftingResult(new InventoryCrafting(10))==null && recipe.getCraftingResult(null)==null);

  NEIPotionBulletHandler h=new NEIPotionBulletHandler();h.loadUsageRecipes(pot);check(h.arecipes.size()==1);
  NEIPotionBulletHandler.CachedPotionBullet page=(NEIPotionBulletHandler.CachedPotionBullet)h.arecipes.get(0);
  check(page.getIngredients().size()==2 && page.getIngredients().get(1).item.damage==16389);
  saved=ItemNBTHelper.getItemStack(page.getResult().item,"potion");check(saved.damage==16389 && saved.getTagCompound().custom==17);
  h.arecipes.clear();h.loadCraftingRecipes(out);check(h.arecipes.size()==1);
  page=(NEIPotionBulletHandler.CachedPotionBullet)h.arecipes.get(0);
  check(page.getIngredients().get(1).item.damage==16389 && page.getResult().item.getTagCompound().custom==42);
  h.arecipes.clear();h.loadCraftingRecipes("item",new ItemStack(IEContent.itemBullet,1,10));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes("item",new ItemStack(IEContent.itemBullet,1,OreDictionary.WILDCARD_VALUE));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(IEContent.itemBullet,1,2));check(h.arecipes.isEmpty());
  ItemStack malformed=new ItemStack(IEContent.itemBullet,1,10);NBTTagCompound n=new NBTTagCompound();n.setTag("potion",new NBTBase());malformed.setTagCompound(n);
  h.loadCraftingRecipes(malformed);check(h.arecipes.isEmpty());
  h.loadCraftingRecipes("iePotionBullet");check(h.arecipes.size()==1);
 }
}
