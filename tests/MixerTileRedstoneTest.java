import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
public class MixerTileRedstoneTest {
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
  final net.minecraft.item.ItemStack input=new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),4);
  m.setInventorySlotContents(0,input);
  blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.hook=new Runnable(){public void run(){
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
  check(!m.canExtractItem(0,input,0) && !p[16].canExtractItem(-1,input,0));
  check(!p[16].canExtractItem(8,input,0) && !p[16].canExtractItem(0,input,6));
  check(!p[16].canExtractItem(1,input,0) && !p[16].canExtractItem(0,null,0));
  int[] portOffset=MixerLayout.offset(0,-1,1,2,false);String unloaded=World.key(10+portOffset[0],50+portOffset[1],10+portOffset[2]);
  w.unloaded.add(unloaded);check(!p[16].canExtractItem(0,input,0));w.unloaded.remove(unloaded);
  w.isRemote=true;check(!p[16].canExtractItem(0,input,0));w.isRemote=false;
  check(p[16].decrStackSize(0,1).stackSize==1 && m.getStackInSlot(0).stackSize==3);
  m.setInventorySlotContents(0,input);input.stackSize=4;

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
  Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!m.canModifyInventory(player));Protection.hook=null;check(m.canModifyInventory(player));
  int[] d=MixerLayout.offset(0,-1,1,2,false);Protection.deniedPosition=World.key(10+d[0],50+d[1],10+d[2]);check(!m.toggleRedstoneInverted(player));Protection.deniedPosition=null;
  final int[] revoke={0};Protection.hook=new Runnable(){public void run(){if(++revoke[0]==3)Protection.deny=true;}};
  check(!m.toggleRedstoneInverted(player) && !m.isRedstoneInverted());Protection.hook=null;Protection.deny=false;
  Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!m.toggleRedstoneInverted(player));Protection.hook=null;
  final boolean[] recursive={false},blocked={false};Protection.hook=new Runnable(){public void run(){recursive[0]|=m.toggleRedstoneInverted(player);try{m.readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){blocked[0]=true;}}};
  check(m.toggleRedstoneInverted(player));Protection.hook=null;check(!recursive[0] && blocked[0] && m.isRedstoneInverted());
  m.updateEntity();check(m.getDisplayProgress()==10);w.powered=true;m.updateEntity();check(m.getDisplayProgress()==20);
  NBTTagCompound saved=new NBTTagCompound();m.writeCustomNBT(saved,false);World loadWorld=new World();TileEntityMixer load=create(loadWorld)[13];load.readCustomNBT(saved,false);check(load.isRedstoneInverted());load.updateEntity();check(load.getDisplayProgress()==20);loadWorld.powered=true;load.updateEntity();check(load.getDisplayProgress()==30);
  NBTTagCompound packet=new NBTTagCompound();load.writeCustomNBT(packet,true);World clientWorld=new World();clientWorld.isRemote=true;TileEntityMixer client=create(clientWorld)[13];client.readCustomNBT(packet,true);check(client.isRedstoneInverted());
  saved.removeTag("mixerRedstoneInverted");load.readCustomNBT(saved,false);check(!load.isRedstoneInverted());
 }
}
