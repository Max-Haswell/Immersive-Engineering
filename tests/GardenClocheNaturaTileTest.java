import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheNatura;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheHarvestCraft;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheBiomesOPlenty;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class GardenClocheNaturaTileTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static TileEntityGardenCloche machine(){
  World world=new World();TileEntityGardenCloche base=new TileEntityGardenCloche();
  world.put(0,10,0,3,base);world.put(0,11,0,1,new TileEntityGardenCloche());world.put(0,12,0,2,new TileEntityGardenCloche());
  base.fill(ForgeDirection.UP,new FluidStack(FluidRegistry.WATER,1000),true);base.setClientEnergy(5000);return base;
 }
 public static void main(String[] args){
  Item seed=new Item(),crop=new Item(),bush=new Item(),berry=new Item(),turnipSeed=new Item(),food=new Item();
  GameRegistry.items.put("Natura:barley.seed",seed);GameRegistry.items.put("Natura:barleyFood",crop);
  GameRegistry.blocks.put("Natura:N Crops",new Block());GameRegistry.blocks.put("Natura:BerryBush",new Block());
  GameRegistry.items.put("Natura:BerryBush",bush);GameRegistry.items.put("Natura:berry",berry);
  GameRegistry.items.put("BiomesOPlenty:turnipSeeds",turnipSeed);GameRegistry.items.put("BiomesOPlenty:food",food);
  GameRegistry.blocks.put("BiomesOPlenty:turnip",new Block());
  Item naturaMushroom=new Item(), bopMushroom=new Item();
  GameRegistry.items.put("Natura:Glowshroom",naturaMushroom);GameRegistry.blocks.put("Natura:Glowshroom",new Block());
  GameRegistry.items.put("BiomesOPlenty:mushrooms",bopMushroom);GameRegistry.blocks.put("BiomesOPlenty:mushrooms",new Block());
  check(GardenClocheNatura.register()==12 && GardenClocheBiomesOPlenty.register() && GardenClocheBiomesOPlenty.registerMushrooms()==34);
  Item bopBamboo=new Item(),bopSapling=new Item(); Block bambooBlock=new Block(),bopSaplingBlock=new Block();
  GameRegistry.items.put("BiomesOPlenty:bamboo",bopBamboo);GameRegistry.blocks.put("BiomesOPlenty:bamboo",bambooBlock);
  GameRegistry.items.put("BiomesOPlenty:saplings",bopSapling);GameRegistry.blocks.put("BiomesOPlenty:saplings",bopSaplingBlock);
  check(GardenClocheBiomesOPlenty.registerExtras()==3);
  for(int meta:new int[]{0,15}) {
   TileEntityGardenCloche tree=machine(); tree.setInventorySlotContents(0,new ItemStack(Blocks.dirt)); tree.setInventorySlotContents(1,new ItemStack(bopSapling,1,meta));
   for(int i=0;i<320;i++)tree.updateEntity();
   check(tree.getStackInSlot(3)!=null && tree.getStackInSlot(3).getItem()==(meta==0?Items.apple:food));
   check(tree.getStackInSlot(3).getItemDamage()==(meta==0?0:8) && tree.getStackInSlot(1).getItemDamage()==meta);
  }
  TileEntityGardenCloche bamboo=machine(); bamboo.setInventorySlotContents(0,new ItemStack(Blocks.dirt)); bamboo.setInventorySlotContents(1,new ItemStack(bopBamboo));
  for(int i=0;i<320;i++)bamboo.updateEntity();
  check(bamboo.getStackInSlot(3)!=null && bamboo.getStackInSlot(3).getItem()==bopBamboo && bamboo.getStackInSlot(3).stackSize==2 && bamboo.getProgress()==1689);
  // Real tile execution on world stubs, including an unload/reload mid-cycle.
  Block appleTree=new Block(),mapleTree=new Block(),paperTree=new Block();Item syrup=new Item();
  GameRegistry.blocks.put("harvestcraft:pamappleSapling",appleTree);
  GameRegistry.blocks.put("harvestcraft:pammapleSapling",mapleTree);
  GameRegistry.blocks.put("harvestcraft:pampaperbarkSapling",paperTree);
  GameRegistry.items.put("harvestcraft:maplesyrupItem",syrup);
  check(GardenClocheHarvestCraft.registerFruitTrees()==3);
  Block[] fruitTrees={appleTree,mapleTree,paperTree};Item[] fruits={Items.apple,syrup,Items.paper};
  for(int tree=0;tree<fruitTrees.length;tree++) {
   TileEntityGardenCloche before=machine();before.setInventorySlotContents(0,new ItemStack(Blocks.dirt));before.setInventorySlotContents(1,new ItemStack(fruitTrees[tree]));
   for(int i=0;i<100;i++)before.updateEntity();
   NBTTagCompound save=new NBTTagCompound();before.writeCustomNBT(save,false);
   TileEntityGardenCloche after=machine();after.readCustomNBT(save,false);
   for(int i=0;i<220;i++)after.updateEntity();
   check(after.getStackInSlot(3)!=null && after.getStackInSlot(3).getItem()==fruits[tree] && after.getStackInSlot(3).stackSize==2);
   check(after.getStackInSlot(1)!=null && after.getStackInSlot(1).getItem()==new ItemStack(fruitTrees[tree]).getItem());
   check(after.getStackInSlot(0)!=null && after.getStackInSlot(0).getItem()==new ItemStack(Blocks.dirt).getItem());
  }
  TileEntityGardenCloche cotton=machine(); cotton.setInventorySlotContents(0,new ItemStack(Blocks.dirt));cotton.setInventorySlotContents(1,new ItemStack(seed,1,1));
  check(cotton.isItemValidForSlot(1,new ItemStack(seed,1,1)));
  for(int i=0;i<320;i++)cotton.updateEntity();
  check(cotton.getStackInSlot(3)!=null && cotton.getStackInSlot(3).getItem()==crop && cotton.getStackInSlot(3).getItemDamage()==3 && cotton.getStackInSlot(3).stackSize==2);
  check(cotton.getStackInSlot(1).getItem()==seed && cotton.getProgress()==0);
  TileEntityGardenCloche berryMachine=machine();berryMachine.setInventorySlotContents(0,new ItemStack(Blocks.dirt));berryMachine.setInventorySlotContents(1,new ItemStack(bush,1,3));
  for(int i=0;i<320;i++)berryMachine.updateEntity();
  check(berryMachine.getStackInSlot(3)!=null && berryMachine.getStackInSlot(3).getItem()==berry && berryMachine.getStackInSlot(3).getItemDamage()==3);
  check(berryMachine.getProgress()==1689 && berryMachine.getStackInSlot(1).getItem()==bush);
  TileEntityGardenCloche mushroom=machine();mushroom.setInventorySlotContents(0,new ItemStack(Blocks.dirt,1,2));mushroom.setInventorySlotContents(1,new ItemStack(naturaMushroom,1,2));
  check(mushroom.isItemValidForSlot(1,new ItemStack(naturaMushroom,1,2)));
  for(int i=0;i<320;i++)mushroom.updateEntity();
  check(mushroom.getStackInSlot(3)!=null && mushroom.getStackInSlot(3).getItem()==naturaMushroom && mushroom.getStackInSlot(3).getItemDamage()==2 && mushroom.getStackInSlot(3).stackSize==2);
  check(mushroom.getStackInSlot(1).getItemDamage()==2 && mushroom.getStackInSlot(1).stackSize==1);
  TileEntityGardenCloche shadow=machine();shadow.setInventorySlotContents(0,new ItemStack(Blocks.end_stone));shadow.setInventorySlotContents(1,new ItemStack(bopMushroom,1,5));
  for(int i=0;i<320;i++)shadow.updateEntity();
  check(shadow.getStackInSlot(3)!=null && shadow.getStackInSlot(3).getItem()==bopMushroom && shadow.getStackInSlot(3).getItemDamage()==5 && shadow.getStackInSlot(3).stackSize==2);
  check(shadow.getStackInSlot(1).getItemDamage()==5 && shadow.getStackInSlot(1).stackSize==1);
  TileEntityGardenCloche turnip=machine();turnip.setInventorySlotContents(0,new ItemStack(Blocks.dirt));turnip.setInventorySlotContents(1,new ItemStack(turnipSeed));
  for(int i=0;i<320;i++)turnip.updateEntity();
  check(turnip.getStackInSlot(3)!=null && turnip.getStackInSlot(3).getItem()==food && turnip.getStackInSlot(3).getItemDamage()==11);
 }
}
