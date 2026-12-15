import blusunrize.immersiveengineering.common.util.compat.GardenClocheMFR;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;import net.minecraft.init.Items;
import net.minecraft.item.Item;import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;import net.minecraftforge.fluids.FluidStack;
public class GardenClocheMFRTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(!GardenClocheMFR.register());Item fertilizer=new Item();GameRegistry.items.put("MineFactoryReloaded:fertilizer",fertilizer);check(GardenClocheMFR.register());
  int registrations=blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer.getEntries().size();
  check(GardenClocheMFR.register() && blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer.getEntries().size()==registrations);
  check(TileEntityGardenCloche.fertilizerMultiplier(new ItemStack(fertilizer))==1.25f);
  check(TileEntityGardenCloche.fertilizerMultiplier(new ItemStack(fertilizer,1,1))==0);
  ItemStack tagged=new ItemStack(fertilizer);tagged.stackTagCompound=new net.minecraft.nbt.NBTTagCompound();check(TileEntityGardenCloche.fertilizerMultiplier(tagged)==0);
  World w=new World();TileEntityGardenCloche t=new TileEntityGardenCloche();w.put(0,10,0,0,t);
  t.setInventorySlotContents(0,new ItemStack(Blocks.dirt));t.setInventorySlotContents(1,new ItemStack(Items.wheat_seeds));t.setInventorySlotContents(2,new ItemStack(fertilizer,2));
  t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);t.setClientEnergy(5000);t.updateEntity();
  check(t.getProgress()==10 && t.getWater()==750 && t.getEnergy()==4992 && t.getStackInSlot(2).stackSize==1);
 }
}
