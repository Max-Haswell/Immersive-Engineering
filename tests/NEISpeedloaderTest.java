import blusunrize.immersiveengineering.client.nei.NEISpeedloaderHandler;
import blusunrize.immersiveengineering.common.IEContent;
import codechicken.nei.PositionedStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import java.util.List;
public class NEISpeedloaderTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  NEISpeedloaderHandler h=new NEISpeedloaderHandler();
  h.loadCraftingRecipes(new ItemStack(IEContent.itemRevolver,1,0));check(h.arecipes.isEmpty());
  h.loadCraftingRecipes(new ItemStack(IEContent.itemRevolver,1,1));check(h.arecipes.size()==1);
  NEISpeedloaderHandler.CachedSpeedloader page=(NEISpeedloaderHandler.CachedSpeedloader)h.arecipes.get(0);
  List<PositionedStack> in=page.getIngredients();check(in.size()==9);
  for(int i=0;i<9;i++){
   check(in.get(i).x==25+i%3*18 && in.get(i).y==6+i/3*18);
   check(in.get(i).item.getItem()==(i==4?IEContent.itemRevolver:IEContent.itemBullet) && in.get(i).item.getItemDamage()==(i==4?1:2));
  }
  ItemStack result=page.getResult().item;check(result.getItem()==IEContent.itemRevolver && result.getItemDamage()==1 && result.rounds.length==8);
  for(ItemStack bullet:result.rounds)check(bullet.getItem()==IEContent.itemBullet && bullet.getItemDamage()==2 && bullet.stackSize==1);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(IEContent.itemBullet,1,2));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes(new ItemStack(IEContent.itemBullet,1,3));check(h.arecipes.isEmpty());
  h.loadUsageRecipes(new ItemStack(IEContent.itemRevolver,1,OreDictionary.WILDCARD_VALUE));check(h.arecipes.size()==1);
  h.arecipes.clear();ItemStack occupied=new ItemStack(IEContent.itemRevolver,1,1);net.minecraft.nbt.NBTTagCompound tag=new net.minecraft.nbt.NBTTagCompound();net.minecraft.nbt.NBTTagList inv=new net.minecraft.nbt.NBTTagList();inv.count=1;tag.setTag("Inv",inv);occupied.setTagCompound(tag);h.loadUsageRecipes(occupied);check(h.arecipes.isEmpty());
  h.arecipes.clear();h.loadCraftingRecipes((ItemStack)null);h.loadUsageRecipes((ItemStack)null);check(h.arecipes.isEmpty());
  h.loadCraftingRecipes("item",new ItemStack(IEContent.itemRevolver,1,1));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadUsageRecipes("item",new ItemStack(IEContent.itemBullet,1,2));check(h.arecipes.size()==1);
  h.arecipes.clear();h.loadCraftingRecipes("ieSpeedloaderLoad");check(h.arecipes.size()==1);
 }
}
