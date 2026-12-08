import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
public class GardenClocheManualWaterTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Setup {
  World w=new World();TileEntityGardenCloche t=new TileEntityGardenCloche();EntityPlayer p=new EntityPlayer();
  Setup(){w.put(0,10,0,3,t);w.put(0,11,0,1,new TileEntityGardenCloche());w.put(0,12,0,2,new TileEntityGardenCloche());p.worldObj=w;}
  void held(ItemStack s){p.inventory.items[0]=s;}
  boolean run(int y){return t.fillHeldWater(p,y,1);}
 }
 public static void main(String[] args){
  Setup b=new Setup();b.held(new ItemStack(Items.water_bucket));check(b.run(12));check(b.t.getWater()==1000 && b.p.getHeldItem().getItem()==Items.bucket);
  b.held(new ItemStack(Items.potionitem));check(b.run(11));check(b.t.getWater()==1250 && b.p.getHeldItem().getItem()==Items.glass_bottle);
  b.held(new ItemStack(Items.water_bucket));check(b.run(10));check(b.t.getWater()==2250);
  Setup full=new Setup();full.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,3500),true);full.held(new ItemStack(Items.water_bucket));check(!full.run(10));check(full.t.getWater()==3500 && full.p.getHeldItem().getItem()==Items.water_bucket);
  full.held(new ItemStack(Items.potionitem));check(full.run(10) && full.t.getWater()==3750);
  Setup bad=new Setup();bad.held(new ItemStack(Items.potionitem,1,1));check(!bad.run(10));bad.held(new ItemStack(Items.potionitem,2,0));check(!bad.run(10));ItemStack tagged=new ItemStack(Items.water_bucket);tagged.stackTagCompound=new NBTTagCompound();bad.held(tagged);check(!bad.run(10));check(bad.t.getWater()==0);
  Setup wrong=new Setup();Fluid other=new Fluid();GardenClocheFluidFertilizer.register(other,1.2f);wrong.t.fill(ForgeDirection.UP,new FluidStack(other,1000),true);wrong.held(new ItemStack(Items.water_bucket));check(!wrong.run(10) && wrong.t.getWater()==1000 && wrong.p.getHeldItem().getItem()==Items.water_bucket);
  Setup denied=new Setup();denied.held(new ItemStack(Items.water_bucket));Protection.deniedPosition="0,12,0";check(!denied.run(12) && denied.t.getWater()==0);Protection.deniedPosition=null;
  denied.p.edit=false;check(!denied.run(10));denied.p.edit=true;denied.p.distance=65;check(!denied.run(10));denied.p.distance=0;check(!denied.run(13));check(!denied.t.fillHeldWater(denied.p,10,6));
  Setup revoke=new Setup();revoke.held(new ItemStack(Items.water_bucket));revoke.p.inventory.hook=new Runnable(){public void run(){Protection.deny=true;}};check(!revoke.run(10));Protection.deny=false;check(revoke.t.getWater()==0 && revoke.p.getHeldItem().getItem()==Items.bucket);
  Setup nested=new Setup();nested.held(new ItemStack(Items.water_bucket));final boolean[] entered={false};nested.p.inventory.hook=new Runnable(){public void run(){entered[0]|=nested.run(10);check(nested.t.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true)==0);}};check(nested.run(10));check(!entered[0] && nested.t.getWater()==1000);
  Setup shifted=new Setup();shifted.held(new ItemStack(Items.water_bucket));shifted.p.inventory.hook=new Runnable(){public void run(){shifted.p.inventory.currentItem=1;}};check(!shifted.run(10) && shifted.t.getWater()==0);
  Setup failed=new Setup();failed.held(new ItemStack(Items.water_bucket));failed.p.inventory.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!failed.run(10) && failed.t.getWater()==0 && failed.t.canModifyInventory());
  Setup broken=new Setup();broken.held(new ItemStack(Items.water_bucket));broken.w.remove(0,12,0);check(!broken.run(10) && broken.t.getWater()==0);
  Setup remote=new Setup();remote.w.isRemote=true;remote.held(new ItemStack(Items.water_bucket));check(!remote.run(10) && remote.t.getWater()==0);
  World old=new World();TileEntityGardenCloche legacy=new TileEntityGardenCloche();old.put(0,10,0,0,legacy);EntityPlayer player=new EntityPlayer();player.worldObj=old;player.inventory.items[0]=new ItemStack(Items.water_bucket);check(legacy.fillHeldWater(player,10,1) && legacy.getWater()==1000);
 }
}
