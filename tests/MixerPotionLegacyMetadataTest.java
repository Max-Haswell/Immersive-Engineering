import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerPotionRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

public class MixerPotionLegacyMetadataTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static MixerRecipe transition(int in,int out,ItemStack item){
  for(MixerRecipe r:MixerRecipe.getRecipes()){
   FluidStack f=r.getFluidInput();
   if(f.tag!=null && f.tag.getInteger("IEPotionMeta")==in && r.getFluidOutput().tag.getInteger("IEPotionMeta")==out && r.plan(f,new ItemStack[]{item})!=null) return r;
  }
  return null;
 }
 static int bottles(int meta){int n=0;for(BottlingMachineRecipe b:BottlingMachineRecipe.recipes)if(b.output.getItemDamage()==meta)n++;return n;}
 public static void main(String[] args){
  // These numeric checks distinguish actual 1.7.10 flags from the simplified 100/200 test fixtures.
  check(PotionHelper.applyIngredient(0,"wart")==16);
  check(PotionHelper.applyIngredient(16,"gunpowder")==0);
  check(PotionHelper.applyIngredient(16,"sugar")==8194);
  check(PotionHelper.applyIngredient(16,"fermented")==8200);
  check(PotionHelper.applyIngredient(8194,"gunpowder")==16386);
  check(PotionHelper.applyIngredient(16386,"redstone")==16450);
  check(PotionHelper.applyIngredient(16386,"fermented")==24586);
  check(MixerPotionRecipe.register(new Fluid("legacy")));
  check(transition(16,8194,new ItemStack(Items.sugar))!=null);
  check(transition(16,8200,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(16,8200,new ItemStack(Items.sugar))==null && bottles(8200)==1);
  check(transition(8194,16386,new ItemStack(Items.gunpowder))!=null);
  check(transition(16386,16450,new ItemStack(Items.redstone))!=null);
  check(transition(16386,24586,new ItemStack(Items.fermented_spider_eye))!=null);
  check(bottles(16386)==1 && bottles(16450)==1 && bottles(24586)==1);
  check(bottles(16400)==0);
  // Corrupting water breathing yields Harming in pre-1.9 metadata.
  check(transition(8205,8204,new ItemStack(Items.fermented_spider_eye))!=null);
 }
}
