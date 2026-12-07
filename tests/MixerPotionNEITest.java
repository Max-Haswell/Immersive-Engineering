import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.client.nei.NEIMixerHandler;
import blusunrize.immersiveengineering.client.nei.MixerPotionNEILookup;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.*;
public class MixerPotionNEITest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static FluidStack potion(int meta){NBTTagCompound tag=new NBTTagCompound();tag.setInteger("IEPotionMeta",meta);return new FluidStack(IEContent.fluidMixerPotion,1000,tag);}
 public static void main(String[] args){
  IEContent.fluidMixerPotion=new Fluid("ie_potion");
  MixerRecipe.addRecipe(potion(16),new FluidStack(FluidRegistry.WATER,1000),new Object[]{new ItemStack(Items.nether_wart)},6400);
  MixerRecipe.addRecipe(potion(101),potion(16),new Object[]{new ItemStack(Items.sugar)},6400);
  MixerRecipe.addRecipe(potion(101|0x4000),potion(101),new Object[]{new ItemStack(Items.gunpowder)},6400);
  NEIMixerHandler h=new NEIMixerHandler();ItemStack awkward=new ItemStack(Items.potionitem,1,16);
  h.loadCraftingRecipes(awkward);check(h.arecipes.size()==1);h.arecipes.clear();
  h.loadUsageRecipes(awkward);check(h.arecipes.size()==1);h.arecipes.clear();
  h.loadUsageRecipes("item",new ItemStack(Items.potionitem,1,0));check(h.arecipes.size()==1);h.arecipes.clear();
  h.loadCraftingRecipes("item",new ItemStack(Items.potionitem,1,101|0x4000));check(h.arecipes.size()==1);h.arecipes.clear();
  h.loadCraftingRecipes(new ItemStack(Items.potionitem,1,102));check(h.arecipes.isEmpty());
  h.loadCraftingRecipes(new ItemStack(Items.potionitem,1,32767));check(h.arecipes.isEmpty());
  awkward.stackTagCompound=new NBTTagCompound();awkward.stackTagCompound.setString("CustomPotionEffects","x");
  h.loadCraftingRecipes(awkward);check(h.arecipes.isEmpty() && MixerPotionNEILookup.fluidForBottle(awkward)==null);
  // Registered fluid and potion both match: still a single NEI result.
  FluidContainerRegistry.bucket=new ItemStack(Items.potionitem);FluidContainerRegistry.content=potion(16);
  h.loadCraftingRecipes(new ItemStack(Items.potionitem,1,16));check(h.arecipes.size()==1);h.arecipes.clear();
  h.loadUsageRecipes(new ItemStack(Items.potionitem,1,16));check(h.arecipes.size()==1);h.arecipes.clear();
  FluidContainerRegistry.bucket=null;IEContent.fluidMixerPotion=null;
  h.loadCraftingRecipes(new ItemStack(Items.potionitem,1,16));check(h.arecipes.isEmpty());
  h.loadUsageRecipes(new ItemStack(Items.potionitem,1,0));check(h.arecipes.size()==1);
 }
}
