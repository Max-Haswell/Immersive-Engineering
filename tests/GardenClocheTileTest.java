import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFluidFertilizer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import com.gamerforea.immersiveengineering.Protection;

public class GardenClocheTileTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static TileEntityGardenCloche[] create(World w){
  TileEntityGardenCloche[] p={new TileEntityGardenCloche(),new TileEntityGardenCloche(),new TileEntityGardenCloche()};
  for(int i=0;i<3;i++)w.put(0,10+i,0,i==0?3:i,p[i]);return p;
 }
 static void prepare(TileEntityGardenCloche base){
  base.setInventorySlotContents(0,new ItemStack(Blocks.dirt));base.setInventorySlotContents(1,new ItemStack(Items.wheat_seeds));
  base.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);base.setClientEnergy(5000);
 }
 static final class Target extends TileEntity implements IInventory {
  ItemStack[] stacks=new ItemStack[2];boolean fail;
  public int getSizeInventory(){return 2;}public ItemStack getStackInSlot(int i){return stacks[i];}
  public ItemStack decrStackSize(int i,int n){return null;}public ItemStack getStackInSlotOnClosing(int i){return null;}
  public void setInventorySlotContents(int i,ItemStack s){stacks[i]=s;if(fail)throw new RuntimeException("after write");}
  public String getInventoryName(){return "target";}public boolean hasCustomInventoryName(){return false;}
  public int getInventoryStackLimit(){return 64;}public boolean isUseableByPlayer(EntityPlayer p){return true;}
  public void openInventory(){}public void closeInventory(){}public boolean isItemValidForSlot(int i,ItemStack s){return true;}
 }
 public static void main(String[] args){
  // The rear output must never wrap to the opposite edge of integer coordinates.
  World boundary=new World();TileEntityGardenCloche[] edge={new TileEntityGardenCloche(),new TileEntityGardenCloche(),new TileEntityGardenCloche()};
  for(int i=0;i<3;i++)boundary.put(0,10+i,Integer.MAX_VALUE,i==0?3:i,edge[i]);
  edge[0].setOwner(new EntityPlayer());edge[0].setFacing(2);edge[0].setInventorySlotContents(3,new ItemStack(Items.wheat,4));boundary.time=8;
  Target wrapped=new Target();boundary.put(0,11,Integer.MIN_VALUE,0,wrapped);edge[0].updateEntity();
  check(wrapped.stacks[0]==null && edge[0].getStackInSlot(3).stackSize==4);
  // Built-in crops match their real metadata; custom subtypes retain their own recipe priority.
  ItemStack taggedSeed=new ItemStack(Items.wheat_seeds,1,1), dirt=new ItemStack(Blocks.dirt);
  World subtypeWorld=new World();TileEntityGardenCloche subtype=create(subtypeWorld)[0];
  for(int side:new int[]{-1,6,100}){
   check(subtype.getAccessibleSlotsFromSide(side).length==0);
   check(!subtype.canInsertItem(1,new ItemStack(Items.wheat_seeds),side));
   check(!subtype.canExtractItem(3,new ItemStack(Items.wheat),side));
  }
  for(int side=1;side<=5;side++)check(subtype.canInsertItem(1,new ItemStack(Items.wheat_seeds),side));
  check(!subtype.canInsertItem(1,new ItemStack(Items.wheat_seeds),0));
  check(TileEntityGardenCloche.builtinHarvest(new ItemStack(Items.wheat_seeds),dirt)!=null);
  check(TileEntityGardenCloche.builtinHarvest(taggedSeed,dirt)==null && !subtype.isItemValidForSlot(1,taggedSeed));
  GardenClocheRecipe customSeed=GardenClocheRecipe.createRecipe(taggedSeed,dirt,new ItemStack[]{new ItemStack(Items.carrot)},null,0);
  GardenClocheRecipe.registerRecipe(customSeed);
  check(subtype.isItemValidForSlot(1,taggedSeed) && TileEntityGardenCloche.harvestFor(taggedSeed,dirt)[0].getItem()==Items.carrot);
  check(TileEntityGardenCloche.harvestFor(new ItemStack(Items.wheat_seeds),dirt)[0].getItem()==Items.wheat);
  GardenClocheRecipe.removeRecipe(customSeed);
  ItemStack wheatSeed=new ItemStack(Items.wheat_seeds),sandSoil=new ItemStack(Blocks.sand);
  GardenClocheRecipe replacement=GardenClocheRecipe.createRecipe(wheatSeed,dirt,new ItemStack[]{new ItemStack(Items.carrot)},null,0);
  GardenClocheRecipe.registerRecipe(replacement);
  GardenClocheRecipe.BuiltinExclusion pair=GardenClocheRecipe.excludeBuiltin(wheatSeed,dirt), all=GardenClocheRecipe.excludeBuiltin(wheatSeed,null);
  check(TileEntityGardenCloche.builtinHarvest(wheatSeed,dirt)==null && TileEntityGardenCloche.harvestFor(wheatSeed,dirt)[0].getItem()==Items.carrot);
  check(GardenClocheRecipe.removeBuiltinExclusion(pair) && TileEntityGardenCloche.builtinHarvest(wheatSeed,dirt)==null);
  check(GardenClocheRecipe.isBuiltinExcluded(wheatSeed,sandSoil) && GardenClocheRecipe.removeBuiltinExclusion(all));
  check(TileEntityGardenCloche.builtinHarvest(wheatSeed,dirt)[0].getItem()==Items.wheat && !GardenClocheRecipe.removeBuiltinExclusion(all));
  GardenClocheRecipe.removeRecipe(replacement);
  Item[] builtinSeeds={Items.wheat_seeds,Items.carrot,Items.potato,blusunrize.immersiveengineering.common.IEContent.itemSeeds,
   Items.pumpkin_seeds,Items.melon_seeds,Items.nether_wart,Items.reeds,
   Item.getItemFromBlock(Blocks.cactus),Item.getItemFromBlock(Blocks.red_mushroom),Item.getItemFromBlock(Blocks.brown_mushroom)};
  ItemStack[] soils={dirt,dirt,dirt,dirt,dirt,dirt,new ItemStack(Blocks.soul_sand),new ItemStack(Blocks.sand),
   new ItemStack(Blocks.sand),new ItemStack(Blocks.mycelium),new ItemStack(Blocks.mycelium)};
  for(int i=0;i<builtinSeeds.length;i++){
   check(TileEntityGardenCloche.builtinHarvest(new ItemStack(builtinSeeds[i],1,0),soils[i])!=null);
   check(TileEntityGardenCloche.builtinHarvest(new ItemStack(builtinSeeds[i],1,1),soils[i])==null);
  }
  // Redstone polarity is permission checked, saved and applied to actual progress.
  World rsWorld=new World();final TileEntityGardenCloche rs=create(rsWorld)[0];prepare(rs);final EntityPlayer rsPlayer=new EntityPlayer();rsPlayer.worldObj=rsWorld;rsPlayer.openContainer=new Object();
  check(!rs.isRedstoneInverted());rs.updateEntity();check(rs.getProgress()==8);
  rsPlayer.edit=false;check(!rs.toggleRedstoneInverted(rsPlayer));rsPlayer.edit=true;Protection.deny=true;check(!rs.toggleRedstoneInverted(rsPlayer));Protection.deny=false;
  final int[] revoke={0};Protection.hook=new Runnable(){public void run(){if(++revoke[0]==2)Protection.deny=true;}};
  check(!rs.toggleRedstoneInverted(rsPlayer) && !rs.isRedstoneInverted());Protection.hook=null;Protection.deny=false;check(rs.canModifyInventory());
  final boolean[] guiNested={false};Protection.hook=new Runnable(){public void run(){guiNested[0]|=rs.canModifyInventoryForPlayer(rsPlayer);}};
        check(rs.canModifyInventoryForPlayer(rsPlayer));Protection.hook=null;check(!guiNested[0]);
        Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!rs.canModifyInventoryForPlayer(rsPlayer));Protection.hook=null;
        final boolean[] accessNested={false};Protection.hook=new Runnable(){public void run(){accessNested[0]|=rs.canAccessContainer(rsPlayer);}};
        check(rs.canAccessContainer(rsPlayer));Protection.hook=null;check(!accessNested[0]);
        rsPlayer.inventory.items[0]=new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),2);
        Protection.hook=new Runnable(){public void run(){rsPlayer.getHeldItem().stackSize--;}};
        check(!rs.canAccessContainer(rsPlayer));Protection.hook=null;rsPlayer.inventory.items[0]=null;
check(rs.canModifyInventoryForPlayer(rsPlayer));
        Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!rs.toggleRedstoneInverted(rsPlayer));Protection.hook=null;check(rs.canModifyInventory());
  final Object originalContainer=rsPlayer.openContainer;
  final int[] changeScreenCalls={0};Protection.hook=new Runnable(){public void run(){changeScreenCalls[0]++;rsPlayer.openContainer=null;}};
  check(!rs.toggleRedstoneInverted(rsPlayer) && !rs.isRedstoneInverted() && changeScreenCalls[0]==1);
  Protection.hook=null;rsPlayer.openContainer=originalContainer;
  rsPlayer.inventory.items[0]=new ItemStack(Items.wheat,1);final int[] changeHeldCalls={0};
  Protection.hook=new Runnable(){public void run(){changeHeldCalls[0]++;rsPlayer.inventory.items[0]=new ItemStack(Items.carrot,1);}};
  check(!rs.toggleRedstoneInverted(rsPlayer) && !rs.isRedstoneInverted() && changeHeldCalls[0]==1);
  Protection.hook=null;rsPlayer.inventory.items[0]=null;
  final boolean[] nested={false};Protection.hook=new Runnable(){public void run(){nested[0]|=rs.toggleRedstoneInverted(rsPlayer);}};
  check(rs.toggleRedstoneInverted(rsPlayer));Protection.hook=null;check(!nested[0] && rs.isRedstoneInverted());
  rs.updateEntity();check(rs.getProgress()==8);rsWorld.powered=true;rs.updateEntity();check(rs.getProgress()==16);
  NBTTagCompound rsSave=new NBTTagCompound();rs.writeCustomNBT(rsSave,false);World rsLoadedWorld=new World();TileEntityGardenCloche rsLoaded=create(rsLoadedWorld)[0];rsLoaded.readCustomNBT(rsSave,false);
  check(rsLoaded.isRedstoneInverted());rsLoaded.updateEntity();check(rsLoaded.getProgress()==16);rsLoadedWorld.powered=true;rsLoaded.updateEntity();check(rsLoaded.getProgress()==24);
  NBTTagCompound rsPacket=new NBTTagCompound();rsLoaded.writeCustomNBT(rsPacket,true);World rsClientWorld=new World();rsClientWorld.isRemote=true;TileEntityGardenCloche rsClient=create(rsClientWorld)[0];rsClient.readCustomNBT(rsPacket,true);check(rsClient.isRedstoneInverted());
  rsSave.removeTag("clocheRedstoneInverted");rsLoaded.readCustomNBT(rsSave,false);check(!rsLoaded.isRedstoneInverted());
  // Dose duration is bounded, synchronized and fixed for an already-prepared dose.
  blusunrize.immersiveengineering.common.Config.duration=10;
  World durationWorld=new World();TileEntityGardenCloche duration=create(durationWorld)[0];prepare(duration);duration.updateEntity();
  check(duration.getFertilizerCapacity()==10 && duration.getFertilizerTicks()==9 && duration.getWater()==750);
  blusunrize.immersiveengineering.common.Config.duration=20;
  NBTTagCompound durationSave=new NBTTagCompound();duration.writeCustomNBT(durationSave,false);
  World loadedDurationWorld=new World();TileEntityGardenCloche loadedDuration=create(loadedDurationWorld)[0];loadedDuration.readCustomNBT(durationSave,false);
  check(loadedDuration.getFertilizerCapacity()==10 && loadedDuration.getFertilizerTicks()==9);
  for(int i=0;i<9;i++)loadedDuration.updateEntity();check(loadedDuration.getFertilizerTicks()==0 && loadedDuration.getWater()==750);
  loadedDuration.updateEntity();check(loadedDuration.getFertilizerCapacity()==20 && loadedDuration.getFertilizerTicks()==19 && loadedDuration.getWater()==500);
  NBTTagCompound legacyDose=(NBTTagCompound)durationSave.copy();legacyDose.removeTag("fertilizerCapacity");
  World legacyDoseWorld=new World();TileEntityGardenCloche legacyDoseTile=create(legacyDoseWorld)[0];legacyDoseTile.readCustomNBT(legacyDose,false);check(legacyDoseTile.getFertilizerCapacity()==6000 && legacyDoseTile.getFertilizerTicks()==9);
  blusunrize.immersiveengineering.common.Config.duration=6000;
  // Fluid and solid base modifiers affect only newly prepared nutrient doses.
  blusunrize.immersiveengineering.common.Config.fluidPercent=50;
  World fluidBoostWorld=new World();TileEntityGardenCloche fluidBoost=create(fluidBoostWorld)[0];prepare(fluidBoost);fluidBoost.updateEntity();check(fluidBoost.getProgress()==4);
  NBTTagCompound fluidBoostSave=new NBTTagCompound();fluidBoost.writeCustomNBT(fluidBoostSave,false);
  blusunrize.immersiveengineering.common.Config.fluidPercent=100;
  World boostReloadWorld=new World();TileEntityGardenCloche boostReload=create(boostReloadWorld)[0];boostReload.readCustomNBT(fluidBoostSave,false);boostReload.updateEntity();check(boostReload.getProgress()==8);
  blusunrize.immersiveengineering.common.Config.solidPercent=200;
  World solidBoostWorld=new World();TileEntityGardenCloche solidBoost=create(solidBoostWorld)[0];prepare(solidBoost);solidBoost.setInventorySlotContents(2,new ItemStack(Items.dye,1,15));solidBoost.updateEntity();
  check(solidBoost.getProgress()==20 && solidBoost.getStackInSlot(2)==null);
  blusunrize.immersiveengineering.common.Config.solidPercent=100;
  // Ore fertilizer late-registration consumes one item, preserves NBT-independent membership and dose multiplier.
  Item oreFertilizerItem=new Item();GardenClocheFertilizer oreFertilizer=GardenClocheFertilizer.createOreEntry("tileFertilizer",2f);
  GardenClocheFertilizer.registerEntry(oreFertilizer);net.minecraftforge.oredict.OreDictionary.registerOre("tileFertilizer",new ItemStack(oreFertilizerItem,1,7));
  World oreFertWorld=new World();TileEntityGardenCloche oreFertFarm=create(oreFertWorld)[0];prepare(oreFertFarm);
  ItemStack taggedOreFert=new ItemStack(oreFertilizerItem,2,7);taggedOreFert.energy=1;oreFertFarm.setInventorySlotContents(2,taggedOreFert);
  oreFertFarm.updateEntity();check(oreFertFarm.getProgress()==16 && oreFertFarm.getStackInSlot(2).stackSize==1);
  NBTTagCompound oreFertSave=new NBTTagCompound();oreFertFarm.writeCustomNBT(oreFertSave,false);GardenClocheFertilizer.removeEntry(oreFertilizer);
  World oreFertReloadWorld=new World();TileEntityGardenCloche oreFertReload=create(oreFertReloadWorld)[0];oreFertReload.readCustomNBT(oreFertSave,false);
  oreFertReload.updateEntity();check(oreFertReload.getProgress()==32 && oreFertReload.getStackInSlot(2).stackSize==1);
  // A fertilizer callback must not apply an entry removed or replaced during resolution.
  final Item changedEmpty=new Item();final GardenClocheFertilizer[] oldFert={null},newFert={null};final boolean[] switchFert={true};
  Item changingFert=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){
   if(switchFert[0]){switchFert[0]=false;GardenClocheFertilizer.removeEntry(oldFert[0]);GardenClocheFertilizer.registerEntry(newFert[0]);}
   return new ItemStack(changedEmpty);
  }};
  oldFert[0]=GardenClocheFertilizer.createEntry(new ItemStack(changingFert),1.25f);newFert[0]=GardenClocheFertilizer.createEntry(new ItemStack(changingFert),2f);GardenClocheFertilizer.registerEntry(oldFert[0]);
  World changingWorld=new World();TileEntityGardenCloche changing=create(changingWorld)[0];prepare(changing);changing.setInventorySlotContents(2,new ItemStack(changingFert));changing.updateEntity();
  check(changing.getProgress()==0 && changing.getWater()==1000 && changing.getEnergy()==5000 && changing.getStackInSlot(2)!=null && changing.getStackInSlot(3)==null);
  changing.updateEntity();check(changing.getProgress()==16 && changing.getWater()==750 && changing.getStackInSlot(3).getItem()==changedEmpty);GardenClocheFertilizer.removeEntry(newFert[0]);
  // A callback may also replace the liquid registration before the dose is committed.
  final net.minecraftforge.fluids.Fluid changingFluid=new net.minecraftforge.fluids.Fluid();
  final GardenClocheFluidFertilizer.Entry oldFluid=GardenClocheFluidFertilizer.createEntry(changingFluid,1.5f),newFluid=GardenClocheFluidFertilizer.createEntry(changingFluid,2f);
  GardenClocheFluidFertilizer.registerEntry(oldFluid);final boolean[] switchFluid={true};
  Item fluidCallback=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){
   if(switchFluid[0]){switchFluid[0]=false;GardenClocheFluidFertilizer.removeEntry(oldFluid);GardenClocheFluidFertilizer.registerEntry(newFluid);}return new ItemStack(changedEmpty);
  }};
  GardenClocheFertilizer fluidCallbackFert=GardenClocheFertilizer.createEntry(new ItemStack(fluidCallback),1f);GardenClocheFertilizer.registerEntry(fluidCallbackFert);
  World changingFluidWorld=new World();TileEntityGardenCloche changingFluidFarm=create(changingFluidWorld)[0];
  changingFluidFarm.setInventorySlotContents(0,new ItemStack(Blocks.dirt));changingFluidFarm.setInventorySlotContents(1,new ItemStack(Items.wheat_seeds));changingFluidFarm.setInventorySlotContents(2,new ItemStack(fluidCallback));
  changingFluidFarm.fill(ForgeDirection.UP,new FluidStack(changingFluid,1000),true);changingFluidFarm.setClientEnergy(5000);changingFluidFarm.updateEntity();
  check(changingFluidFarm.getProgress()==0 && changingFluidFarm.getWater()==1000 && changingFluidFarm.getEnergy()==5000 && changingFluidFarm.getStackInSlot(2)!=null);
  changingFluidFarm.updateEntity();check(changingFluidFarm.getProgress()==16 && changingFluidFarm.getWater()==750);GardenClocheFertilizer.removeEntry(fluidCallbackFert);GardenClocheFluidFertilizer.removeEntry(newFluid);
  // A reentrant config change is observed before consuming a dose.
  final boolean[] switchDuration={true};Item configCallback=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){
   if(switchDuration[0]){switchDuration[0]=false;blusunrize.immersiveengineering.common.Config.duration=12;}return new ItemStack(changedEmpty);
  }};
  GardenClocheFertilizer configFert=GardenClocheFertilizer.createEntry(new ItemStack(configCallback),1.25f);GardenClocheFertilizer.registerEntry(configFert);
  World configWorld=new World();TileEntityGardenCloche configFarm=create(configWorld)[0];prepare(configFarm);configFarm.setInventorySlotContents(2,new ItemStack(configCallback));configFarm.updateEntity();
  check(configFarm.getProgress()==0 && configFarm.getWater()==1000 && configFarm.getEnergy()==5000 && configFarm.getStackInSlot(2)!=null);
  configFarm.updateEntity();check(configFarm.getFertilizerCapacity()==12 && configFarm.getFertilizerTicks()==11);GardenClocheFertilizer.removeEntry(configFert);blusunrize.immersiveengineering.common.Config.duration=6000;
  // Container fertilizers reserve output space before spending resources.
  final Item emptyJar=new Item();Item filledJar=new Item(){
   public boolean hasContainerItem(ItemStack stack){return true;}
   public ItemStack getContainerItem(ItemStack stack){return new ItemStack(emptyJar);}
  };
  GardenClocheFertilizer.register(new ItemStack(filledJar),1.25f);
  World jarWorld=new World();TileEntityGardenCloche jarFarm=create(jarWorld)[0];prepare(jarFarm);
  jarFarm.setInventorySlotContents(2,new ItemStack(filledJar,2));Item junk=new Item();
  for(int i=3;i<7;i++)jarFarm.setInventorySlotContents(i,new ItemStack(junk,64));
  jarFarm.updateEntity();check(jarFarm.getProgress()==0 && jarFarm.getEnergy()==5000 && jarFarm.getWater()==1000 && jarFarm.getStackInSlot(2).stackSize==2);
  jarFarm.setInventorySlotContents(3,null);jarFarm.updateEntity();
  check(jarFarm.getProgress()==10 && jarFarm.getEnergy()==4992 && jarFarm.getWater()==750 && jarFarm.getStackInSlot(2).stackSize==1);
  check(jarFarm.getStackInSlot(3).getItem()==emptyJar && jarFarm.getStackInSlot(3).stackSize==1);
  Item badJar=new Item(){public boolean hasContainerItem(ItemStack stack){return true;}public ItemStack getContainerItem(ItemStack stack){return null;}};
  GardenClocheFertilizer.register(new ItemStack(badJar),1.25f);World badJarWorld=new World();TileEntityGardenCloche badJarFarm=create(badJarWorld)[0];prepare(badJarFarm);badJarFarm.setInventorySlotContents(2,new ItemStack(badJar));
  badJarFarm.updateEntity();check(badJarFarm.getProgress()==0 && badJarFarm.getEnergy()==5000 && badJarFarm.getWater()==1000 && badJarFarm.getStackInSlot(2)!=null);
  // A Forge container callback mutating a previously held input is rejected before spending.
  final ItemStack[] oldInput={null};final boolean[] dirtyJarArmed={false};
  Item dirtyJar=new Item(){public boolean hasContainerItem(ItemStack stack){return true;}public ItemStack getContainerItem(ItemStack stack){if(dirtyJarArmed[0])oldInput[0].energy=5;return new ItemStack(emptyJar);}};
  GardenClocheFertilizer.register(new ItemStack(dirtyJar),1.25f);World dirtyJarWorld=new World();TileEntityGardenCloche dirtyJarFarm=create(dirtyJarWorld)[0];prepare(dirtyJarFarm);dirtyJarFarm.setInventorySlotContents(2,new ItemStack(dirtyJar));
  oldInput[0]=dirtyJarFarm.getStackInSlot(1);dirtyJarArmed[0]=true;dirtyJarFarm.updateEntity();
  check(dirtyJarFarm.getProgress()==0 && dirtyJarFarm.getEnergy()==5000 && dirtyJarFarm.getWater()==1000 && dirtyJarFarm.getStackInSlot(2)!=null && dirtyJarFarm.getStackInSlot(3)==null);
  // Container and harvest must both fit when a new dose begins on the final tick.
  blusunrize.immersiveengineering.common.Config.duration=319;
  World combinedWorld=new World();TileEntityGardenCloche combined=create(combinedWorld)[0];prepare(combined);
  for(int i=0;i<319;i++)combined.updateEntity();check(combined.getProgress()==2552 && combined.getFertilizerTicks()==0);
  combined.setInventorySlotContents(2,new ItemStack(filledJar));for(int i=3;i<7;i++)combined.setInventorySlotContents(i,new ItemStack(junk,64));
  combined.setInventorySlotContents(3,null);combined.setInventorySlotContents(4,null);
  int combinedRF=combined.getEnergy(),combinedWater=combined.getWater();combined.updateEntity();
  check(combined.getProgress()==2552 && combined.getEnergy()==combinedRF && combined.getWater()==combinedWater && combined.getStackInSlot(2)!=null);
  combined.setInventorySlotContents(5,null);combined.updateEntity();
  check(combined.getProgress()==0 && combined.getStackInSlot(2)==null && combined.getStackInSlot(3).getItem()==Items.wheat && combined.getStackInSlot(4).getItem()==Items.wheat_seeds && combined.getStackInSlot(5).getItem()==emptyJar);
  blusunrize.immersiveengineering.common.Config.duration=6000;
  // Server speed is sent to clients and does not use the client's local configuration.
  blusunrize.immersiveengineering.common.Config.growth=200;
  World speedWorld=new World();TileEntityGardenCloche speed=create(speedWorld)[0];prepare(speed);speed.updateEntity();
  check(speed.getProgress()==16 && speed.getEnergy()==4992);
  NBTTagCompound speedPacket=new NBTTagCompound();speed.writeCustomNBT(speedPacket,true);check(speedPacket.getInteger("clocheVisualSpeed")==200);
  World speedRemoteWorld=new World();speedRemoteWorld.isRemote=true;TileEntityGardenCloche speedRemote=create(speedRemoteWorld)[0];speedRemote.readCustomNBT(speedPacket,true);
  blusunrize.immersiveengineering.common.Config.growth=25;speedRemote.updateEntity();check(speedRemote.getVisualProgress(0)==32);
  speed.updateEntity();check(speed.getProgress()==18);speed.writeCustomNBT(speedPacket,true);speedRemote.readCustomNBT(speedPacket,true);speedRemote.updateEntity();check(speedRemote.getVisualProgress(0)==20);
  blusunrize.immersiveengineering.common.Config.growth=100;
  // Full harvest waits without charging when the output is blocked.
  World farmWorld=new World();TileEntityGardenCloche farm=create(farmWorld)[0];prepare(farm);
  Item block=new Item();for(int i=3;i<7;i++)farm.setInventorySlotContents(i,new ItemStack(block,64));
  for(int i=0;i<319;i++)farm.updateEntity();
  check(farm.getProgress()==2552);int rfBefore=farm.getEnergy(), doseBefore=farm.getFertilizerTicks();
  farm.updateEntity();check(farm.getProgress()==2552 && farm.getEnergy()==rfBefore && farm.getFertilizerTicks()==doseBefore);
  farm.setInventorySlotContents(3,null);farm.setInventorySlotContents(4,null);farm.updateEntity();
  check(farm.getProgress()==0 && farm.getStackInSlot(3).getItem()==Items.wheat && farm.getStackInSlot(3).stackSize==2);
  check(farm.getStackInSlot(4).getItem()==Items.wheat_seeds && farm.getStackInSlot(4).stackSize==1);
  // A callback holding an old input reference must not make the saved harvest plan commit.
  final ItemStack[] leaked={null};final boolean[] armed={false};
  Item trickyOutput=new Item(){@Override public int getItemStackLimit(ItemStack stack){if(armed[0]){armed[0]=false;leaked[0].energy=17;}return 64;}};
  Item trickySeed=new Item(),trickySoil=new Item();
  GardenClocheRecipe tricky=GardenClocheRecipe.createRecipe(new ItemStack(trickySeed),new ItemStack(trickySoil),new ItemStack[]{new ItemStack(trickyOutput)},null,0);
  GardenClocheRecipe.registerRecipe(tricky);World mutationWorld=new World();TileEntityGardenCloche mutation=create(mutationWorld)[0];
  mutation.setInventorySlotContents(0,new ItemStack(trickySoil));mutation.setInventorySlotContents(1,new ItemStack(trickySeed));mutation.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);mutation.setClientEnergy(5000);
  for(int i=0;i<319;i++)mutation.updateEntity();check(mutation.getProgress()==2552);leaked[0]=mutation.getStackInSlot(1);armed[0]=true;
  int beforeMutation=mutation.getEnergy();mutation.updateEntity();check(!armed[0] && mutation.getProgress()==0 && mutation.getEnergy()==beforeMutation && mutation.getStackInSlot(3)==null);
  GardenClocheRecipe.removeRecipe(tricky);
  // Visual packets follow active growth, pauses and reset without storing transient phase on disk.
  World visWorld=new World();TileEntityGardenCloche visual=create(visWorld)[0];prepare(visual);visual.updateEntity();
  NBTTagCompound desc=new NBTTagCompound();visual.writeCustomNBT(desc,true);check(desc.getBoolean("clocheVisualActive"));
  World remoteWorld=new World();remoteWorld.isRemote=true;TileEntityGardenCloche remote=create(remoteWorld)[0];remote.readCustomNBT(desc,true);remote.updateEntity();check(remote.getVisualProgress(0)==16 && remote.getProgress()==8);
  visWorld.powered=true;visual.updateEntity();visual.writeCustomNBT(desc,true);remote.readCustomNBT(desc,true);remote.updateEntity();check(remote.getVisualProgress(1)==8);
  NBTTagCompound disk=(NBTTagCompound)desc.copy();visual.writeCustomNBT(disk,false);check(!disk.hasKey("clocheVisualActive"));
  // Paid progress persists for the same inputs, including the first nutrient dose.
  World w=new World();TileEntityGardenCloche[] parts=create(w);TileEntityGardenCloche b=parts[0];prepare(b);
  b.updateEntity();check(b.getProgress()==8 && b.getEnergy()==4992 && b.getWater()==750 && b.getFertilizerTicks()==5999);
  NBTTagCompound saved=new NBTTagCompound();b.writeCustomNBT(saved,false);check(saved.hasKey("clocheProgressKey",10));
  World w2=new World();TileEntityGardenCloche[] p2=create(w2);p2[0].readCustomNBT(saved,false);p2[0].updateEntity();
  check(p2[0].getProgress()==16 && p2[0].getWater()==750 && p2[0].getEnergy()==4984);
  // Old worlds do not inherit unsnapshotted progress and do not refund RF.
  NBTTagCompound legacy=(NBTTagCompound)saved.copy();legacy.removeTag("clocheProgressKey");
  World w3=new World();TileEntityGardenCloche old=create(w3)[0];old.readCustomNBT(legacy,false);
  w3.powered=true;old.updateEntity();check(old.getProgress()==8);w3.powered=false;old.updateEntity();check(old.getProgress()==8 && old.getEnergy()==4984);
  // External live-stack mutation is noticed even without a setter.
  p2[0].getStackInSlot(1).energy=1;p2[0].updateEntity();check(p2[0].getProgress()==8 && p2[0].getEnergy()==4976);
  // Recipe registry changes invalidate existing paid progress.
  Item seed=new Item(),soil=new Item(),fruitA=new Item(),fruitB=new Item();
  GardenClocheRecipe a=GardenClocheRecipe.createRecipe(new ItemStack(seed),new ItemStack(soil),new ItemStack[]{new ItemStack(fruitA)},null,0);
  GardenClocheRecipe bRecipe=GardenClocheRecipe.createRecipe(new ItemStack(seed),new ItemStack(soil),new ItemStack[]{new ItemStack(fruitB)},null,0);
  GardenClocheRecipe.registerRecipe(a);
  World w4=new World();TileEntityGardenCloche custom=create(w4)[0];custom.setInventorySlotContents(0,new ItemStack(soil));custom.setInventorySlotContents(1,new ItemStack(seed));custom.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,500),true);custom.setClientEnergy(500);
  custom.updateEntity();custom.updateEntity();check(custom.getProgress()==16);
  GardenClocheRecipe.removeRecipe(a);GardenClocheRecipe.registerRecipe(bRecipe);custom.updateEntity();check(custom.getProgress()==8 && custom.getEnergy()==476);
  GardenClocheRecipe.removeRecipe(bRecipe);
  // Actually Additions registration uses the 1.7 metadata and fertilizer during the real tile cycle.
  Item aaSeed=new Item(),aaMisc=new Item(),aaFert=new Item();net.minecraft.block.Block aaPlant=new net.minecraft.block.Block();
  cpw.mods.fml.common.registry.GameRegistry.items.put("ActuallyAdditions:itemCanolaSeed",aaSeed);
  cpw.mods.fml.common.registry.GameRegistry.items.put("ActuallyAdditions:itemMisc",aaMisc);
  cpw.mods.fml.common.registry.GameRegistry.items.put("ActuallyAdditions:itemFertilizer",aaFert);
  cpw.mods.fml.common.registry.GameRegistry.blocks.put("ActuallyAdditions:blockCanola",aaPlant);
  check(blusunrize.immersiveengineering.common.util.compat.GardenClocheActuallyAdditions.register()==1);
  World aaWorld=new World();TileEntityGardenCloche aaFarm=create(aaWorld)[0];
  aaFarm.setInventorySlotContents(0,new ItemStack(Blocks.dirt));aaFarm.setInventorySlotContents(1,new ItemStack(aaSeed));aaFarm.setInventorySlotContents(2,new ItemStack(aaFert));
  aaFarm.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);aaFarm.setClientEnergy(5000);
  for(int i=0;i<256;i++)aaFarm.updateEntity();
  check(aaFarm.getProgress()==0 && aaFarm.getStackInSlot(2)==null && aaFarm.getStackInSlot(3).getItem()==aaMisc && aaFarm.getStackInSlot(3).getItemDamage()==13 && aaFarm.getStackInSlot(3).stackSize==3 && aaFarm.getStackInSlot(4).getItem()==aaSeed);
  // HarvestCraft discovery feeds the real tile recipe path and survives reload.
  Item hcSeed=new Item(),hcFood=new Item();net.minecraft.block.Block hcCrop=new net.minecraft.block.Block();
  cpw.mods.fml.common.registry.GameRegistry.items.put("harvestcraft:blackberryseedItem",hcSeed);
  cpw.mods.fml.common.registry.GameRegistry.items.put("harvestcraft:blackberryItem",hcFood);
  cpw.mods.fml.common.registry.GameRegistry.blocks.put("harvestcraft:pamblackberryCrop",hcCrop);
  check(blusunrize.immersiveengineering.common.util.compat.GardenClocheHarvestCraft.registerCrops()==1);
  World hcWorld=new World();TileEntityGardenCloche hcFarm=create(hcWorld)[0];
  hcFarm.setInventorySlotContents(0,new ItemStack(Blocks.dirt));hcFarm.setInventorySlotContents(1,new ItemStack(hcSeed));
  hcFarm.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);hcFarm.setClientEnergy(5000);
  for(int i=0;i<100;i++)hcFarm.updateEntity();NBTTagCompound hcSave=new NBTTagCompound();hcFarm.writeCustomNBT(hcSave,false);
  World hcReloadWorld=new World();TileEntityGardenCloche hcReload=create(hcReloadWorld)[0];hcReload.readCustomNBT(hcSave,false);
  for(int i=100;i<320;i++)hcReload.updateEntity();
  check(hcReload.getProgress()==0 && hcReload.getStackInSlot(3).getItem()==hcFood && hcReload.getStackInSlot(3).stackSize==3 && hcReload.getStackInSlot(4).getItem()==hcSeed);
  // The HarvestCraft product itself can be planted without awarding an extra seed.
  World foodWorld=new World();TileEntityGardenCloche foodFarm=create(foodWorld)[0];
  foodFarm.setInventorySlotContents(0,new ItemStack(Blocks.dirt));foodFarm.setInventorySlotContents(1,new ItemStack(hcFood));
  foodFarm.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);foodFarm.setClientEnergy(5000);
  for(int i=0;i<320;i++)foodFarm.updateEntity();
  check(foodFarm.getStackInSlot(3).getItem()==hcFood && foodFarm.getStackInSlot(3).stackSize==3 && foodFarm.getStackInSlot(4)==null && foodFarm.getStackInSlot(1).getItem()==hcFood);
  // Water-crop substrate is a retained water bucket, distinct from consumed tank water.
  Item riceSeed=new Item(),riceFood=new Item();Block ricePlant=new Block();
  cpw.mods.fml.common.registry.GameRegistry.items.put("harvestcraft:riceseedItem",riceSeed);
  cpw.mods.fml.common.registry.GameRegistry.items.put("harvestcraft:riceItem",riceFood);
  cpw.mods.fml.common.registry.GameRegistry.blocks.put("harvestcraft:pamriceCrop",ricePlant);
  check(blusunrize.immersiveengineering.common.util.compat.GardenClocheHarvestCraft.registerCrops()==2);
  World riceWorld=new World();TileEntityGardenCloche riceFarm=create(riceWorld)[0];
  riceFarm.setInventorySlotContents(0,new ItemStack(Items.water_bucket));riceFarm.setInventorySlotContents(1,new ItemStack(riceFood));
  riceFarm.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);riceFarm.setClientEnergy(5000);
  for(int i=0;i<100;i++)riceFarm.updateEntity();NBTTagCompound riceSave=new NBTTagCompound();riceFarm.writeCustomNBT(riceSave,false);
  World riceReloadWorld=new World();TileEntityGardenCloche riceReload=create(riceReloadWorld)[0];riceReload.readCustomNBT(riceSave,false);
  for(int i=100;i<320;i++)riceReload.updateEntity();
  check(riceReload.getStackInSlot(0).getItem()==Items.water_bucket && riceReload.getStackInSlot(1).getItem()==riceFood && riceReload.getStackInSlot(3).getItem()==riceFood && riceReload.getStackInSlot(3).stackSize==3 && riceReload.getWater()==750);
  // An ore-soil recipe resolves late registrations and survives a world save.
  Item oreSeed=new Item(),oreSoil=new Item(),oreFruit=new Item();
  GardenClocheRecipe oreCrop=GardenClocheRecipe.createOreSoilGrowthRecipe(new ItemStack(oreSeed),"testClocheSoil",new ItemStack[]{new ItemStack(oreFruit)},null,0,100,0);
  GardenClocheRecipe.registerRecipe(oreCrop);net.minecraftforge.oredict.OreDictionary.registerOre("testClocheSoil",new ItemStack(oreSoil,1,2));
  World oreWorld=new World();TileEntityGardenCloche oreFarm=create(oreWorld)[0];
  oreFarm.setInventorySlotContents(0,new ItemStack(oreSoil,1,2));oreFarm.setInventorySlotContents(1,new ItemStack(oreSeed));
  oreFarm.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);oreFarm.setClientEnergy(5000);
  for(int i=0;i<40;i++)oreFarm.updateEntity();check(oreFarm.getProgress()==320);
  NBTTagCompound oreSave=new NBTTagCompound();oreFarm.writeCustomNBT(oreSave,false);
  World oreReloadWorld=new World();TileEntityGardenCloche oreReload=create(oreReloadWorld)[0];oreReload.readCustomNBT(oreSave,false);
  for(int i=40;i<320;i++)oreReload.updateEntity();check(oreReload.getProgress()==0 && oreReload.getStackInSlot(3).getItem()==oreFruit);
  GardenClocheRecipe.removeRecipe(oreCrop);
  // Optional Magical Crops goes through the real tile, including reload and harvest.
  Item magicalSeed=new Item(),magicalEssence=new Item();Block magicalPlant=new Block();
  cpw.mods.fml.common.registry.GameRegistry.items.put("magicalcrops:magicalcrops_IronSeeds",magicalSeed);
  cpw.mods.fml.common.registry.GameRegistry.items.put("magicalcrops:magicalcrops_IronEssence",magicalEssence);
  cpw.mods.fml.common.registry.GameRegistry.blocks.put("magicalcrops:magicalcrops_IronCrop",magicalPlant);
  check(blusunrize.immersiveengineering.common.util.compat.GardenClocheMagicalCrops.register()==1);
  World magicWorld=new World();TileEntityGardenCloche magic=create(magicWorld)[0];magic.setInventorySlotContents(0,new ItemStack(Blocks.dirt));magic.setInventorySlotContents(1,new ItemStack(magicalSeed));
  magic.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);magic.setClientEnergy(5000);for(int i=0;i<100;i++)magic.updateEntity();
  NBTTagCompound magicSave=new NBTTagCompound();magic.writeCustomNBT(magicSave,false);World magicReloadWorld=new World();TileEntityGardenCloche magicReload=create(magicReloadWorld)[0];magicReload.readCustomNBT(magicSave,false);
  for(int i=100;i<320;i++)magicReload.updateEntity();check(magicReload.getProgress()==0 && magicReload.getStackInSlot(3).getItem()==magicalEssence && magicReload.getStackInSlot(1).getItem()==magicalSeed);
  // Ender Lily ignores nutrient speed, preserves fractional progress across reload and yields one pearl.
  Item lilySeed=new Item();Block lilyPlant=new Block();
  cpw.mods.fml.common.registry.GameRegistry.items.put("ExtraUtilities:plant/ender_lilly",lilySeed);
  cpw.mods.fml.common.registry.GameRegistry.blocks.put("ExtraUtilities:plant/ender_lilly",lilyPlant);
  check(blusunrize.immersiveengineering.common.util.compat.GardenClocheExtraUtilities.register());
  World lilyWorld=new World();TileEntityGardenCloche lily=create(lilyWorld)[0];
  lily.setInventorySlotContents(0,new ItemStack(Blocks.end_stone));lily.setInventorySlotContents(1,new ItemStack(lilySeed));lily.setInventorySlotContents(2,new ItemStack(Items.dye,1,15));
  lily.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);lily.setClientEnergy(16000);lily.updateEntity();
  NBTTagCompound lilySave=new NBTTagCompound();lily.writeCustomNBT(lilySave,false);
  check(lilySave.getInteger("clocheProgressRemainder")==8 && lily.getStackInSlot(2)==null);
  World lilyReloadWorld=new World();TileEntityGardenCloche lilyReload=create(lilyReloadWorld)[0];lilyReload.readCustomNBT(lilySave,false);
  for(int i=1;i<80000;i++){if(i%1000==0)lilyReload.setClientEnergy(16000);if(i%6000==0)lilyReload.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,250),true);lilyReload.updateEntity();}
  check(lilyReload.getProgress()==0 && lilyReload.getStackInSlot(3).getItem()==Items.ender_pearl && lilyReload.getStackInSlot(3).stackSize==1 && lilyReload.getStackInSlot(1).getItem()==lilySeed);
  // Slow crop preserves sub-unit paid progress and does not transfer it across recipes.
  Item slowSeed=new Item(),slowSoil=new Item(),slowFruit=new Item();
  GardenClocheRecipe slowBase=GardenClocheRecipe.createRecipe(new ItemStack(slowSeed),new ItemStack(slowSoil),new ItemStack[]{new ItemStack(slowFruit)},null,0);
  GardenClocheRecipe slowRecipe=GardenClocheRecipe.withGrowthDivisor(slowBase,100);
  GardenClocheRecipe.registerRecipe(slowRecipe);World slowWorld=new World();TileEntityGardenCloche slow=create(slowWorld)[0];
  slow.setInventorySlotContents(0,new ItemStack(slowSoil));slow.setInventorySlotContents(1,new ItemStack(slowSeed));slow.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);slow.setClientEnergy(10000);
  slow.updateEntity();check(slow.getProgress()==0 && slow.getEnergy()==9992);
  NBTTagCompound slowSave=new NBTTagCompound();slow.writeCustomNBT(slowSave,false);
  check(slowSave.getInteger("clocheProgressRemainder")==8 && slowSave.hasKey("clocheProgressKey",10));
  NBTTagCompound slowPacket=new NBTTagCompound();slow.writeCustomNBT(slowPacket,true);check(slowPacket.getInteger("clocheVisualDivisor")==100 && slowPacket.getInteger("clocheProgressRemainder")==8);
  World slowClientWorld=new World();slowClientWorld.isRemote=true;TileEntityGardenCloche slowClient=create(slowClientWorld)[0];slowClient.readCustomNBT(slowPacket,true);
  check(Math.abs(slowClient.getVisualProgress(0)-.08f)<.0001f);slowClient.updateEntity();check(Math.abs(slowClient.getVisualProgress(0)-.16f)<.0001f);
  World slowReloadWorld=new World();TileEntityGardenCloche slowReload=create(slowReloadWorld)[0];slowReload.readCustomNBT(slowSave,false);
  slowReloadWorld.powered=true;slowReload.updateEntity();NBTTagCompound paused=new NBTTagCompound();slowReload.writeCustomNBT(paused,false);check(paused.getInteger("clocheProgressRemainder")==8);
  slowReloadWorld.powered=false;for(int i=0;i<12;i++)slowReload.updateEntity();
  NBTTagCompound slowNext=new NBTTagCompound();slowReload.writeCustomNBT(slowNext,false);check(slowReload.getProgress()==1 && slowNext.getInteger("clocheProgressRemainder")==4);
  GardenClocheRecipe.removeRecipe(slowRecipe);GardenClocheRecipe half=GardenClocheRecipe.withGrowthDivisor(slowBase,2);GardenClocheRecipe.registerRecipe(half);
  slowReload.updateEntity();check(slowReload.getProgress()==4);
  for(int i=1;i<640;i++)slowReload.updateEntity();check(slowReload.getProgress()==0 && slowReload.getStackInSlot(3).getItem()==slowFruit);
  GardenClocheRecipe.removeRecipe(half);
  // An advanced crop has independent speed and retains part of its growth after harvest.
  Item fastSeed=new Item(),fastSoil=new Item(),fastFruit=new Item();
  net.minecraft.block.Block stackedStem=new net.minecraft.block.Block(),stackedTop=new net.minecraft.block.Block();
  GardenClocheRecipe fast=GardenClocheRecipe.createStackedGrowthRecipe(new ItemStack(fastSeed),new ItemStack(fastSoil),new ItemStack[]{new ItemStack(fastFruit)},stackedStem,stackedTop,200,50);
  check(fast.getRenderBlock()==stackedStem && fast.getRenderTop()==stackedTop);
  GardenClocheRecipe.registerRecipe(fast);World advancedWorld=new World();TileEntityGardenCloche advanced=create(advancedWorld)[0];
  advanced.setInventorySlotContents(0,new ItemStack(fastSoil));advanced.setInventorySlotContents(1,new ItemStack(fastSeed));advanced.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);advanced.setClientEnergy(5000);
  advanced.updateEntity();check(advanced.getProgress()==16);NBTTagCompound fastPacket=new NBTTagCompound();advanced.writeCustomNBT(fastPacket,true);check(fastPacket.getInteger("clocheVisualSpeed")==200);
  for(int i=1;i<160;i++)advanced.updateEntity();check(advanced.getProgress()==1280 && advanced.getStackInSlot(3).getItem()==fastFruit);
  NBTTagCompound advancedSave=new NBTTagCompound();advanced.writeCustomNBT(advancedSave,false);
  World advancedReloadWorld=new World();TileEntityGardenCloche advancedReload=create(advancedReloadWorld)[0];advancedReload.readCustomNBT(advancedSave,false);advancedReload.updateEntity();check(advancedReload.getProgress()==1296);
  // An identical harvest with different timing still invalidates old paid growth.
  GardenClocheRecipe.removeRecipe(fast);GardenClocheRecipe normal=GardenClocheRecipe.createRecipe(new ItemStack(fastSeed),new ItemStack(fastSoil),new ItemStack[]{new ItemStack(fastFruit)},null,0);
  GardenClocheRecipe.registerRecipe(normal);advancedReload.updateEntity();check(advancedReload.getProgress()==8);GardenClocheRecipe.removeRecipe(normal);
  // Middle output is rear-only, delegates output mutations and never drops on segment closing.
  p2[0].setInventorySlotContents(3,new ItemStack(Items.wheat,5));
  for(int facing=2;facing<=5;facing++){
   p2[0].setFacing(facing);int back=facing==2?3:facing==3?2:facing==4?5:4;
   for(int side=0;side<=5;side++){
    check((p2[1].getAccessibleSlotsFromSide(side).length==4)==(side==back));
    check(p2[1].canExtractItem(3,p2[0].getStackInSlot(3),side)==(side==back));
    check(!p2[1].canExtractItem(0,p2[0].getStackInSlot(0),side));
    check(p2[2].getAccessibleSlotsFromSide(side).length==0);
   }
  }
  check(p2[1].getStackInSlot(0)==null && p2[1].getStackInSlotOnClosing(3)==null);
  check(p2[1].decrStackSize(3,2).stackSize==2 && p2[0].getStackInSlot(3).stackSize==3);
  ItemStack proxy=p2[1].getStackInSlot(3);proxy.stackSize=2;check(p2[0].getStackInSlot(3).stackSize==3);
  p2[1].setInventorySlotContents(3,proxy);check(p2[0].getStackInSlot(3).stackSize==2);
  p2[1].setInventorySlotContents(3,new ItemStack(Items.wheat,8));check(p2[0].getStackInSlot(3).stackSize==2);
  p2[1].setInventorySlotContents(3,new ItemStack(Items.carrot,1));check(p2[0].getStackInSlot(3).stackSize==2);
  ItemStack tagged=p2[1].getStackInSlot(3);tagged.energy=10;p2[1].setInventorySlotContents(3,tagged);check(p2[0].getStackInSlot(3).energy==0);
  p2[1].setInventorySlotContents(0,null);check(p2[0].getStackInSlot(0)!=null);
  p2[1].setInventorySlotContents(3,null);check(p2[0].getStackInSlot(3)==null);p2[0].setInventorySlotContents(3,new ItemStack(Items.wheat,3));

  w2.unloaded.add(World.key(0,12,0));check(p2[1].getSizeInventory()==0 && p2[1].decrStackSize(3,1)==null);w2.unloaded.clear();
  // Revalidate the receiver after each permission callback, before invoking the next one.
  final World safeWorld=new World();final TileEntityGardenCloche safe=create(safeWorld)[0];prepare(safe);
  safe.setOwner(new EntityPlayer());int ownerAssignments=Protection.ownerAssignments;safe.setOwner(new EntityPlayer());check(Protection.ownerAssignments==ownerAssignments);safe.setFacing(2);safe.setInventorySlotContents(3,new ItemStack(Items.wheat,20));safeWorld.time=8;
  final Target safeTarget=new Target();safeWorld.put(0,11,1,0,safeTarget);final int[] safetyCalls={0};
  Protection.hook=new Runnable(){public void run(){safetyCalls[0]++;safeWorld.unloaded.add(World.key(0,11,1));}};
  safe.updateEntity();check(safetyCalls[0]==1 && safeTarget.stacks[0]==null && safe.getStackInSlot(3).stackSize==20);
  Protection.hook=null;safeWorld.unloaded.clear();safetyCalls[0]=0;
  Protection.hook=new Runnable(){public void run(){if(++safetyCalls[0]==2)safeWorld.put(0,11,1,0,new Target());}};
  safe.updateEntity();check(safetyCalls[0]==2 && safeTarget.stacks[0]==null && safe.getStackInSlot(3).stackSize==20);
  Protection.hook=null;
  // A saved GUI-controlled output switch pauses automatic transfer without stopping growth.
  final World switchWorld=new World();final TileEntityGardenCloche sw=create(switchWorld)[0];prepare(sw);sw.setFacing(2);
  final EntityPlayer operator=new EntityPlayer();operator.worldObj=switchWorld;operator.openContainer=new Object();sw.setOwner(operator);
  sw.setInventorySlotContents(3,new ItemStack(Items.wheat,20));switchWorld.time=8;Target switchTarget=new Target();switchWorld.put(0,11,1,0,switchTarget);
  check(sw.isAutoOutputEnabled());final boolean[] nestedOutput={false};
  Protection.hook=new Runnable(){public void run(){nestedOutput[0]|=sw.toggleAutoOutput(operator);}};
  check(sw.toggleAutoOutput(operator) && !sw.isAutoOutputEnabled() && !nestedOutput[0]);Protection.hook=null;
  sw.updateEntity();check(switchTarget.stacks[0]==null && sw.getStackInSlot(3).stackSize==20 && sw.getProgress()>0);
  NBTTagCompound switchSave=new NBTTagCompound();sw.writeCustomNBT(switchSave,false);
  World savedWorld=new World();TileEntityGardenCloche loaded=create(savedWorld)[0];loaded.readCustomNBT(switchSave,false);
  check(!loaded.isAutoOutputEnabled());switchSave.removeTag("clocheAutoOutputDisabled");loaded.readCustomNBT(switchSave,false);check(loaded.isAutoOutputEnabled());
  final Object screen=operator.openContainer;
  Protection.hook=new Runnable(){public void run(){operator.openContainer=null;}};
  check(!sw.toggleAutoOutput(operator) && !sw.isAutoOutputEnabled());Protection.hook=null;operator.openContainer=screen;
  Protection.deniedPosition=World.key(0,11,0);check(!sw.toggleAutoOutput(operator));Protection.deniedPosition=null;
  check(sw.toggleAutoOutput(operator) && sw.isAutoOutputEnabled());sw.updateEntity();check(switchTarget.stacks[0].stackSize==16);

  // A malicious callback during export cannot re-enter or mutate through public APIs.
  World w5=new World();final TileEntityGardenCloche[] p5=create(w5);final TileEntityGardenCloche source=p5[0];prepare(source);
  source.setOwner(new EntityPlayer());source.setInventorySlotContents(3,new ItemStack(Items.wheat,20));source.setFacing(2);w5.time=8;
  Target target=new Target();w5.put(0,11,1,0,target);final int[] invoked={0};
  Protection.hook=new Runnable(){public void run(){
   if(invoked[0]++>0)return;
   check(!source.canModifyInventory());source.updateEntity();
   ItemStack peek=source.getStackInSlot(3);peek.stackSize=1;check(source.getStackInSlot(3).stackSize==20);
   check(source.decrStackSize(3,1)==null && p5[1].decrStackSize(3,1)==null);
   source.setInventorySlotContents(3,null);p5[1].setInventorySlotContents(3,null);check(source.getStackInSlot(3).stackSize==20);
   check(source.receiveEnergy(ForgeDirection.UP,20,false)==0 && source.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,20),true)==0);
   source.getWaterTank().getFluid().amount=0;source.getTankInfo(ForgeDirection.UP)[0].fluid.amount=0;check(source.getWater()==1000);
   NBTTagCompound bad=new NBTTagCompound();bad.setInteger("x",99);try{source.readFromNBT(bad);throw new AssertionError();}catch(IllegalStateException expected){}
   check(source.xCoord==0);
  }};
  source.updateEntity();Protection.hook=null;
  check(invoked[0]>0 && source.canModifyInventory() && source.getStackInSlot(3).stackSize==4 && target.stacks[0].stackSize==16);
  check(source.getProgress()==8 && source.getWater()==750);
  // A receiver that writes then throws cannot crash the tick or duplicate its reservation.
  World failWorld=new World();TileEntityGardenCloche failed=create(failWorld)[0];prepare(failed);failed.setOwner(new EntityPlayer());failed.setFacing(2);failed.setInventorySlotContents(3,new ItemStack(Items.wheat,20));failWorld.time=8;
  Target badTarget=new Target();badTarget.fail=true;failWorld.put(0,11,1,0,badTarget);failed.updateEntity();
  check(failed.canModifyInventory() && failed.getProgress()==0 && failed.getEnergy()==5000 && failed.getWater()==1000);
  check(failed.getStackInSlot(3).stackSize==4 && badTarget.stacks[0].stackSize==16);

 }
}
