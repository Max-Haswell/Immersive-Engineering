import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
public class MixerTileRedstoneTest {
 static class Target extends net.minecraft.tileentity.TileEntity implements net.minecraftforge.fluids.IFluidHandler {
  int calls;boolean fail;Runnable simulationHook;public int fill(net.minecraftforge.common.util.ForgeDirection d,net.minecraftforge.fluids.FluidStack f,boolean execute){calls++;if(!execute && simulationHook!=null)simulationHook.run();if(fail && execute)throw new IllegalStateException();return f.amount;}
  public net.minecraftforge.fluids.FluidStack drain(net.minecraftforge.common.util.ForgeDirection d,net.minecraftforge.fluids.FluidStack f,boolean b){return null;}
  public net.minecraftforge.fluids.FluidStack drain(net.minecraftforge.common.util.ForgeDirection d,int n,boolean b){return null;}
  public boolean canFill(net.minecraftforge.common.util.ForgeDirection d,net.minecraftforge.fluids.Fluid f){return true;}
  public boolean canDrain(net.minecraftforge.common.util.ForgeDirection d,net.minecraftforge.fluids.Fluid f){return false;}
  public net.minecraftforge.fluids.FluidTankInfo[] getTankInfo(net.minecraftforge.common.util.ForgeDirection d){return new net.minecraftforge.fluids.FluidTankInfo[0];}
 }
 static void check(boolean v){if(!v)throw new AssertionError();}
 static TileEntityMixer[] create(World w){
  TileEntityMixer[] result=new TileEntityMixer[27];
  for(int h=-1;h<=1;h++)for(int l=-1;l<=1;l++)for(int b=-1;b<=1;b++){
   if(MixerLayout.part(h,l,b)==MixerLayout.Part.EMPTY)continue;int i=(h+1)*9+(l+1)*3+b+1;
   TileEntityMixer t=new TileEntityMixer();t.formed=true;t.pos=i;t.facing=2;t.offset=MixerLayout.offset(h,l,b,2,false);
   w.put(10+t.offset[0],50+t.offset[1],10+t.offset[2],t);result[i]=t;
  }return result;
 }
 public static void main(String[] args){
  final World w=new World();final TileEntityMixer[] p=create(w);final TileEntityMixer m=p[13];final EntityPlayer player=new EntityPlayer();player.worldObj=w;
  // An unrelated or malformed part must not borrow a valid controller's inventory.
  TileEntityMixer fake=new TileEntityMixer();fake.formed=true;fake.pos=16;fake.facing=2;fake.offset=new int[]{0,1,1};w.put(10,51,11,fake);
  check(fake.getSizeInventory()==0 && !fake.canInsertItem(0,new net.minecraft.item.ItemStack(new net.minecraft.item.Item()),0));w.remove(10,51,11);
  fake.offset=new int[]{Integer.MIN_VALUE,0,0};w.put(10,51,11,fake);check(fake.getSizeInventory()==0);w.remove(10,51,11);
  World edge=new World();TileEntityMixer edgeMaster=new TileEntityMixer();edgeMaster.formed=true;edgeMaster.pos=13;edgeMaster.facing=2;edgeMaster.offset=new int[]{0,0,0};edge.put(Integer.MAX_VALUE,50,10,edgeMaster);
  check(!edgeMaster.hasIntactStructure());
  m.offset=new int[]{0,0,1};check(p[16].getSizeInventory()==0);m.offset=new int[]{0,0,0};
  final net.minecraft.item.ItemStack input=new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),4);
  m.setInventorySlotContents(0,input);
  check(!m.isItemValidForSlot(0,new net.minecraft.item.ItemStack((net.minecraft.item.Item)null)) && !m.isItemValidForSlot(0,new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),0)));

  blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.hook=new Runnable(){public void run(){
   int assignments=Protection.ownerAssignments;m.setOwner(player);check(Protection.ownerAssignments==assignments);
   net.minecraft.item.ItemStack exposed=m.getStackInSlot(0);check(exposed!=null && exposed!=input);exposed.stackSize=1;
   check(m.decrStackSize(0,1)==null && m.getStackInSlotOnClosing(0)==null);
   m.setInventorySlotContents(0,null);check(!m.isItemValidForSlot(0,input));
   check(p[16].getAccessibleSlotsFromSide(0).length==0 && !p[16].canExtractItem(0,input,0) && !m.canModifyInventory(player));
  }};
  check(m.hasIntactStructure() && !m.isRedstoneInverted());m.updateEntity();
  blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.hook=null;
  check(m.getStackInSlot(0)==input && input.stackSize==4 && m.getDisplayProgress()==10);
  // Input-port extraction is permitted only for a valid, intact server machine.
  check(p[16].canExtractItem(0,input,0) && p[16].canExtractItem(0,input,5));
  check(p[16].canInsertItem(0,input,0) && p[16].canInsertItem(0,input,5));
  for(int side:new int[]{-1,6,99})check(p[16].getAccessibleSlotsFromSide(side).length==0 && !p[16].canInsertItem(0,input,side));

  check(!m.canExtractItem(0,input,0) && !p[16].canExtractItem(-1,input,0));
  check(!p[16].canExtractItem(8,input,0) && !p[16].canExtractItem(0,input,6));
  check(!p[16].canExtractItem(1,input,0) && !p[16].canExtractItem(0,null,0));
  int[] portOffset=MixerLayout.offset(0,-1,1,2,false);String unloaded=World.key(10+portOffset[0],50+portOffset[1],10+portOffset[2]);
  w.unloaded.add(unloaded);check(!p[16].canExtractItem(0,input,0) && !p[16].canInsertItem(0,input,0));w.unloaded.remove(unloaded);
  w.isRemote=true;check(!p[16].canExtractItem(0,input,0) && !p[16].canInsertItem(0,input,0));w.isRemote=false;
  check(p[16].decrStackSize(0,1).stackSize==1 && m.getStackInSlot(0).stackSize==3);
  m.setInventorySlotContents(0,input);input.stackSize=4;

  // Fluid-output mode must not change reentrantly or after a protection callback invalidates access.
  final boolean[] fluidNested={false};Protection.hook=new Runnable(){public void run(){fluidNested[0]|=m.toggleOutputAllFluids(player);}};
  check(m.toggleOutputAllFluids(player) && m.isOutputAllFluids());Protection.hook=null;check(!fluidNested[0]);
  Protection.hook=new Runnable(){public void run(){player.distance=100;}};
  check(!m.toggleOutputAllFluids(player) && m.isOutputAllFluids());Protection.hook=null;player.distance=0;
  Protection.hook=new Runnable(){public void run(){throw new RuntimeException();}};
  check(!m.toggleOutputAllFluids(player));Protection.hook=null;
  check(m.toggleOutputAllFluids(player) && !m.isOutputAllFluids());

  // Active output rechecks both source and receiver after each permission callback.
  m.setOwner(player);int ownerAssignments=Protection.ownerAssignments;m.setOwner(new EntityPlayer());check(Protection.ownerAssignments==ownerAssignments);check(m.toggleOutputAllFluids(player));
  blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=100;
  int[] offset=MixerLayout.offset(-1,-1,0,2,false);final int tx=10+offset[0],ty=50+offset[1],tz=10+offset[2]+1;
  final Target target=new Target();w.put(tx,ty,tz,target);final int[] outputChecks={0};
  Protection.hook=new Runnable(){public void run(){outputChecks[0]++;w.unloaded.add(World.key(tx,ty,tz));}};
  m.updateEntity();check(outputChecks[0]==1 && target.calls==0);Protection.hook=null;w.unloaded.clear();outputChecks[0]=0;
  Protection.hook=new Runnable(){public void run(){if(++outputChecks[0]==2)w.put(tx,ty,tz,new Target());}};
  m.updateEntity();check(outputChecks[0]==2 && target.calls==0);Protection.hook=null;w.put(tx,ty,tz,target);
  target.simulationHook=new Runnable(){public void run(){w.put(tx,ty,tz,new Target());}};
  m.updateEntity();check(target.calls==1);target.simulationHook=null;w.put(tx,ty,tz,target);
  m.updateEntity();check(target.calls==3);blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=0;
  check(m.toggleOutputAllFluids(player));

  // Normal top-only active output is opt-in and runs only after an idle/completed process.
  blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=100;
  blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.forceIdle=true;
  int beforeCalls=target.calls;m.updateEntity();check(target.calls==beforeCalls); // default off
  blusunrize.immersiveengineering.common.Config.mixerIdleTop=true;
  Protection.hook=new Runnable(){public void run(){blusunrize.immersiveengineering.common.Config.mixerIdleTop=false;}};
  m.updateEntity();check(target.calls==beforeCalls);Protection.hook=null;
  blusunrize.immersiveengineering.common.Config.mixerIdleTop=true;
  final boolean[] nestedRead={false};final int progressBefore=m.getDisplayProgress();
  Protection.hook=new Runnable(){public void run(){m.updateEntity();try{m.readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){nestedRead[0]=true;}}};
  m.updateEntity();Protection.hook=null;
  check(nestedRead[0] && m.getDisplayProgress()==progressBefore && target.calls==beforeCalls+2
   && !blusunrize.immersiveengineering.common.blocks.metal.MixerActiveFluidOutput.allMode);
  target.fail=true;m.updateEntity();target.fail=false;
  check(m.canAccessContainer(player)); // An exceptional neighbor must not leave output locked.
  blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.forceIdle=false;
  beforeCalls=target.calls;m.updateEntity();check(target.calls==beforeCalls);
  blusunrize.immersiveengineering.common.Config.mixerIdleTop=false;
  blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=0;

  // A valid edge structure cannot send to a wrapped coordinate on the other side of the world.
  World edgeOutputWorld=new World();TileEntityMixer[] edgeParts=new TileEntityMixer[27];int edgeZ=Integer.MAX_VALUE-1;
  for(int h=-1;h<=1;h++)for(int l=-1;l<=1;l++)for(int b=-1;b<=1;b++){
   if(MixerLayout.part(h,l,b)==MixerLayout.Part.EMPTY)continue;int i=(h+1)*9+(l+1)*3+b+1;
   TileEntityMixer tile=new TileEntityMixer();tile.formed=true;tile.pos=i;tile.facing=2;tile.offset=MixerLayout.offset(h,l,b,2,false);
   edgeOutputWorld.put(10+tile.offset[0],50+tile.offset[1],edgeZ+tile.offset[2],tile);edgeParts[i]=tile;
  }
  TileEntityMixer edgeOutput=edgeParts[13];EntityPlayer edgeOwner=new EntityPlayer();edgeOwner.worldObj=edgeOutputWorld;edgeOutput.setOwner(edgeOwner);
  check(edgeOutput.hasIntactStructure() && edgeOutput.toggleOutputAllFluids(edgeOwner));
  Target wrapped=new Target();int[] edgePort=MixerLayout.offset(-1,-1,0,2,false);
  edgeOutputWorld.put(10+edgePort[0],50+edgePort[1],Integer.MIN_VALUE,wrapped);
  blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=100;edgeOutput.updateEntity();
  check(wrapped.calls==0);blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank.mockAmount=0;

  // Export switching and RF input are server-only, structure-checked and reentrancy-safe.
  net.minecraftforge.common.util.ForgeDirection north=net.minecraftforge.common.util.ForgeDirection.NORTH;
  check(p[22].receiveEnergy(north,256,false)==256);
  check(p[22].receiveEnergy(null,1,false)==0);
  w.isRemote=true;check(p[22].receiveEnergy(north,1,false)==0);w.isRemote=false;
  final boolean[] exportRecursive={false};Protection.hook=new Runnable(){public void run(){exportRecursive[0]|=m.toggleEnergyExport(player);check(p[22].receiveEnergy(north,1,false)==0);}};
  check(m.toggleEnergyExport(player));Protection.hook=null;check(!exportRecursive[0] && m.isEnergyExport());
  check(p[22].receiveEnergy(north,1,false)==0 && p[22].extractEnergy(north,256,false)==256);
  check(m.toggleEnergyExport(player) && !m.isEnergyExport());
  player.edit=false;check(!m.toggleRedstoneInverted(player));check(!m.canModifyInventory(player));player.edit=true;
  check(m.canModifyInventory(player));final boolean[] guiRecursive={false};
  Protection.hook=new Runnable(){public void run(){guiRecursive[0]|=m.canModifyInventory(player);m.setInventorySlotContents(0,null);check(m.decrStackSize(0,1)==null);check(m.getStackInSlot(0)!=input);}};
  check(m.canModifyInventory(player));Protection.hook=null;check(!guiRecursive[0] && m.getStackInSlot(0)==input && input.stackSize==4);
  Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!m.canModifyInventory(player));Protection.hook=null;
        final boolean[] accessNested={false};Protection.hook=new Runnable(){public void run(){accessNested[0]|=m.canAccessContainer(player);}};
        check(m.canAccessContainer(player));Protection.hook=null;check(!accessNested[0]);
        player.inventory.items[0]=new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),2);
        Protection.hook=new Runnable(){public void run(){player.getHeldItem().stackSize--;}};
        check(!m.canAccessContainer(player));Protection.hook=null;player.inventory.items[0]=null;
check(m.canModifyInventory(player));
  int[] d=MixerLayout.offset(0,-1,1,2,false);Protection.deniedPosition=World.key(10+d[0],50+d[1],10+d[2]);check(!m.toggleRedstoneInverted(player));Protection.deniedPosition=null;
  final int[] revoke={0};Protection.hook=new Runnable(){public void run(){if(++revoke[0]==3)Protection.deny=true;}};
  check(!m.toggleRedstoneInverted(player) && !m.isRedstoneInverted());Protection.hook=null;Protection.deny=false;
  Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!m.toggleRedstoneInverted(player));Protection.hook=null;
  final boolean[] recursive={false},blocked={false};Protection.hook=new Runnable(){public void run(){recursive[0]|=m.toggleRedstoneInverted(player);try{m.readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){blocked[0]=true;}}};
  check(m.toggleRedstoneInverted(player));Protection.hook=null;check(!recursive[0] && blocked[0] && m.isRedstoneInverted());
  int progressAtSwitch=m.getDisplayProgress();m.updateEntity();check(m.getDisplayProgress()==progressAtSwitch);w.powered=true;m.updateEntity();check(m.getDisplayProgress()==progressAtSwitch+10);
  NBTTagCompound saved=new NBTTagCompound();m.writeCustomNBT(saved,false);World loadWorld=new World();TileEntityMixer load=create(loadWorld)[13];load.readCustomNBT(saved,false);check(load.isRedstoneInverted());load.updateEntity();check(load.getDisplayProgress()==progressAtSwitch+10);loadWorld.powered=true;load.updateEntity();check(load.getDisplayProgress()==progressAtSwitch+20);
  NBTTagCompound packet=new NBTTagCompound();load.writeCustomNBT(packet,true);World clientWorld=new World();clientWorld.isRemote=true;TileEntityMixer client=create(clientWorld)[13];client.readCustomNBT(packet,true);check(client.isRedstoneInverted());
  saved.removeTag("mixerRedstoneInverted");load.readCustomNBT(saved,false);check(!load.isRedstoneInverted());
 }
}
