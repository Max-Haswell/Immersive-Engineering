import java.util.*;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.crafting.PortedMetalPressRecipes;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;import net.minecraftforge.oredict.OreDictionary;
public class PortedMetalPressTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static ItemStack ore(String name){ItemStack s=new ItemStack(new Object());OreDictionary.ores.put(name,new ArrayList<ItemStack>(Arrays.asList(s)));return s;}
 public static void main(String[] args){
  MetalPressRecipe.recipeList.clear();OreDictionary.ores.clear();
  check(!PortedMetalPressRecipes.registerBullet() && PortedMetalPressRecipes.registerWires().isEmpty());
  ItemStack copper=ore("ingotCopper"),wireCopper=ore("wireCopper"),steel=ore("ingotSteel"),wireSteel=ore("wireSteel"),electrum=ore("ingotElectrum"),wireElectrum=ore("wireElectrum"),aluminum=ore("ingotAluminum"),wireAluminum=ore("wireAluminum");ore("wireUnmatched");
  check(PortedMetalPressRecipes.registerBullet());ItemStack bulletMold=new ItemStack(IEContent.itemMold,1,3);
  MetalPressRecipe bullet=MetalPressRecipe.findRecipe(bulletMold,copper,true);
  check(bullet!=null && bullet.output.item==IEContent.itemBullet && bullet.output.damage==0 && bullet.output.stackSize==2 && bullet.energy==2400 && bullet.inputSize==1);
  check(!PortedMetalPressRecipes.registerBullet());
  List<ItemStack> centers=PortedMetalPressRecipes.registerWires();check(centers.size()==4);
  ItemStack mold=new ItemStack(IEContent.itemMold,1,4);MetalPressRecipe a=MetalPressRecipe.findRecipe(mold,copper,true),b=MetalPressRecipe.findRecipe(mold,steel,true);
  check(a!=null && a.output.item==wireCopper.item && a.output.stackSize==2 && a.energy==2400);
  check(b!=null && b.output.item==wireSteel.item && b.output.stackSize==2 && b.inputSize==1);
  MetalPressRecipe e=MetalPressRecipe.findRecipe(mold,electrum,true),al=MetalPressRecipe.findRecipe(mold,aluminum,true);
  check(e!=null && e.output.item==wireElectrum.item && e.output.stackSize==2 && e.energy==2400);
  check(al!=null && al.output.item==wireAluminum.item && al.output.stackSize==2 && al.energy==2400);
  check(wireCopper.stackSize==1 && wireSteel.stackSize==1 && centers.get(0)!=wireCopper);
  check(PortedMetalPressRecipes.registerWires().size()==4);
  MetalPressRecipe.recipeList.clear();MetalPressRecipe prior=MetalPressRecipe.addRecipe(new ItemStack(new Object()),copper,mold,50);
  ItemStack copperOther=new ItemStack(new Object()), tagged=new ItemStack(new Object()), wildcard=new ItemStack(new Object(),1,32767);
  tagged.tag=1; OreDictionary.getOres("ingotCopper").add(copperOther);OreDictionary.getOres("ingotCopper").add(tagged);OreDictionary.getOres("ingotCopper").add(wildcard);
  check(PortedMetalPressRecipes.registerWires().size()==4 && MetalPressRecipe.findRecipe(mold,copper,true)==prior);
  MetalPressRecipe free=MetalPressRecipe.findRecipe(mold,copperOther,true);
  check(free!=null && free.output.item==wireCopper.item && free.output.stackSize==2 && free.energy==2400);
  check(MetalPressRecipe.findRecipe(mold,tagged,true)==null && MetalPressRecipe.findRecipe(mold,wildcard,true)==null);
  check(PortedMetalPressRecipes.registerWires().size()==4 && MetalPressRecipe.findRecipe(mold,copperOther,true)==free);
  MetalPressRecipe.recipeList.clear();
  MetalPressRecipe priorBullet=MetalPressRecipe.addRecipe(new ItemStack(new Object()),copper,bulletMold,50);
  check(PortedMetalPressRecipes.registerBullet());
  check(MetalPressRecipe.findRecipe(bulletMold,copper,true)==priorBullet);
  MetalPressRecipe freeBullet=MetalPressRecipe.findRecipe(bulletMold,copperOther,true);
  check(freeBullet!=null && freeBullet.output.item==IEContent.itemBullet && freeBullet.output.stackSize==2 && freeBullet.energy==2400);
  check(!PortedMetalPressRecipes.registerBullet());
 }
}
