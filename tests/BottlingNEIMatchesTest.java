import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.client.nei.BottlingNEIMatches;
import blusunrize.immersiveengineering.client.nei.MixerPotionNEILookup;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.*;
public class BottlingNEIMatchesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  IEContent.fluidMixerPotion=new Fluid("potion");
  ItemStack speed=new ItemStack(Items.potionitem,1,101), awkward=new ItemStack(Items.potionitem,1,16);
  FluidStack input=MixerPotionNEILookup.fluidForBottle(speed);
  BottlingMachineRecipe.addRecipe(speed,new ItemStack(Items.glass_bottle),input);
  BottlingMachineRecipe r=BottlingMachineRecipe.recipes.get(0);
  check(BottlingNEIMatches.output(r,speed) && !BottlingNEIMatches.output(r,awkward));
  ItemStack custom=speed.copy();custom.stackTagCompound=new NBTTagCompound();custom.stackTagCompound.setString("CustomPotionEffects","x");
  check(!BottlingNEIMatches.output(r,custom) && MixerPotionNEILookup.fluidForBottle(custom)==null);
  check(BottlingNEIMatches.usage(r,new ItemStack(Items.glass_bottle),null,null));
  check(BottlingNEIMatches.usage(r,speed,null,MixerPotionNEILookup.fluidForBottle(speed)));
  check(!BottlingNEIMatches.usage(r,awkward,null,MixerPotionNEILookup.fluidForBottle(awkward)));
  check(BottlingNEIMatches.fluid(r,input) && !BottlingNEIMatches.fluid(r,MixerPotionNEILookup.fluidForBottle(awkward)));
  check(!BottlingNEIMatches.fluid(null,input) && !BottlingNEIMatches.output(null,speed) && !BottlingNEIMatches.usage(r,null,null,input));
 }
}
