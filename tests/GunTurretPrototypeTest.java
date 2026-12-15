import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class GunTurretPrototypeTest {
 static class CasingTarget extends net.minecraft.tileentity.TileEntity implements net.minecraft.inventory.ISidedInventory {
  ItemStack stored;int side=-1;Runnable callback;
  public int getSizeInventory(){return 1;} public ItemStack getStackInSlot(int s){return stored;}
  public ItemStack decrStackSize(int s,int n){return null;}public ItemStack getStackInSlotOnClosing(int s){return null;}
  public void setInventorySlotContents(int s,ItemStack value){stored=value;if(callback!=null)callback.run();}
  public String getInventoryName(){return "target";}public boolean hasCustomInventoryName(){return false;}public int getInventoryStackLimit(){return 64;}
  public boolean isUseableByPlayer(EntityPlayer p){return false;}public void openInventory(){}public void closeInventory(){}
  public boolean isItemValidForSlot(int slot,ItemStack s){return true;}public int[] getAccessibleSlotsFromSide(int s){side=s;return new int[]{0};}
  public boolean canInsertItem(int i,ItemStack s,int side){return side==1;}public boolean canExtractItem(int i,ItemStack s,int side){return false;}
 }
 static void cycle(TileEntityGunTurretPrototype tile){World w=tile.worldObj;int phase=(tile.xCoord^tile.zCoord)&15;while(w.time%20!=phase){tile.updateEntity();w.time++;}for(int n=0;n<5;n++){tile.updateEntity();w.time++;}w.tickShots();}
 static void check(boolean value){if(!value)throw new AssertionError();}
 static class Monster extends EntityLivingBase implements IMob {}
 static class HostilePlayer extends EntityPlayer implements IMob {}
 static class HostileAnimal extends net.minecraft.entity.passive.EntityAnimal implements IMob {}
 static class OwnedNeutral extends EntityLivingBase implements net.minecraft.entity.IEntityOwnable {}
 static class Battery extends net.minecraft.item.Item implements cofh.api.energy.IEnergyContainerItem {
  Runnable hook; public int receiveEnergy(ItemStack s,int n,boolean sim){if(!sim){s.energy+=n;if(hook!=null)hook.run();}return n;}
  public int extractEnergy(ItemStack s,int n,boolean sim){return 0;} public int getEnergyStored(ItemStack s){return s.energy;} public int getMaxEnergyStored(ItemStack s){return 1000;}
 }
 public static void main(String[] args){
  final World world=new World(); final TileEntityGunTurretPrototype tile=new TileEntityGunTurretPrototype();
  tile.worldObj=world;world.tile=tile;
  final EntityPlayer player=new EntityPlayer();player.worldObj=world;
  check(tile.canAccessGui(player));Protection.deny=true;check(!tile.canAccessGui(player));Protection.deny=false;
  final boolean[] guiNested={false};Protection.interactHook=new Runnable(){public void run(){guiNested[0]|=tile.canAccessGui(player);check(!tile.toggleEnabled(player));}};
  check(tile.canAccessGui(player));Protection.interactHook=null;check(!guiNested[0]);
  player.inventory.held=new ItemStack(IEContent.itemBullet,1,2);
  Protection.interactHook=new Runnable(){public void run(){player.inventory.held.stackSize++;}};
  check(!tile.toggleEnabled(player) && !tile.isEnabled());Protection.interactHook=null;
  Protection.interactHook=new Runnable(){public void run(){player.inventory.currentItem++;}};
  check(!tile.toggleRange(player) && !tile.isShortRange());Protection.interactHook=null;player.inventory.currentItem=0;
  Protection.interactHook=new Runnable(){public void run(){throw new RuntimeException("denied");}};
  check(!tile.toggleExport(player) && !tile.isExport());Protection.interactHook=null;
  Protection.interactHook=new Runnable(){public void run(){check(!tile.isUseableByPlayer(player));}};
  check(tile.isUseableByPlayer(player));Protection.interactHook=null;player.inventory.held=null;
  final Object control=new Object();player.openContainer=control;
  Protection.interactHook=new Runnable(){public void run(){player.openContainer=null;}};
  check(!tile.toggleEnabled(player,control) && !tile.isEnabled());Protection.interactHook=null;
  player.openContainer=control;check(tile.toggleEnabled(player,control) && tile.isEnabled());check(tile.toggleEnabled(player,control) && !tile.isEnabled());player.openContainer=null;


  Monster hostile=new Monster();hostile.worldObj=world;hostile.posX=5;hostile.posY=0;hostile.posZ=0;
  EntityLivingBase passive=new EntityLivingBase();passive.worldObj=world;passive.posX=1;passive.posZ=5;
  HostilePlayer victim=new HostilePlayer();victim.worldObj=world;victim.posX=2;victim.posZ=5;
  world.entities.add(passive);world.entities.add(victim);world.entities.add(hostile);
  for(int meta:new int[]{2,3,4,6,7,8,9})check(TileEntityGunTurretPrototype.isSupportedAmmo(new ItemStack(IEContent.itemBullet,1,meta)));
  for(int meta:new int[]{0,1,5,10,11})check(!TileEntityGunTurretPrototype.isSupportedAmmo(new ItemStack(IEContent.itemBullet,1,meta)));
  ItemStack tagged=new ItemStack(IEContent.itemBullet,1,6);tagged.energy=1;check(!TileEntityGunTurretPrototype.isSupportedAmmo(tagged));
  for(int side:new int[]{-1,6,100})check(tile.getAccessibleSlotsFromSide(side).length==0 && !tile.canInsertItem(0,new ItemStack(IEContent.itemBullet,1,6),side));
  ItemStack bullets=new ItemStack(IEContent.itemBullet,3,2);
  check(tile.isItemValidForSlot(0,bullets) && !tile.isItemValidForSlot(1,bullets));
  tile.setInventorySlotContents(0,bullets);check(tile.receiveEnergy(ForgeDirection.UP,256,false)==256);
  check(tile.toggleEnabled(player));cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3); // no owner
  tile.setOwner(player);int ownerAssignments=Protection.ownerAssignments;tile.setOwner(new EntityPlayer());check(Protection.ownerAssignments==ownerAssignments);world.blocked=true;cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3);
  world.blocked=false;Protection.denyDamage=true;cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3);
  Protection.denyDamage=false;world.loaded=false;cycle(tile);check(hostile.attacks==0);world.loaded=true;
  world.powered=false;cycle(tile);check(hostile.attacks==0);world.powered=true;
  victim.posZ=.33;cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3 && victim.attacks==0);victim.posZ=5;
  passive.posZ=.44;cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3);passive.posZ=5;
  for(int i=0;i<257;i++){net.minecraft.entity.Entity e=new net.minecraft.entity.Entity();e.worldObj=world;e.posX=3;e.posZ=.2;e.collidable=false;world.entities.add(e);}
  cycle(tile);check(hostile.attacks==0 && bullets.stackSize==3);
  while(world.entities.size()>3)world.entities.remove(world.entities.size()-1);
  final Monster moving=hostile;
  Protection.hook=new Runnable(){public void run(){moving.posX=6;}};
  cycle(tile);Protection.hook=null;check(hostile.attacks==0 && bullets.stackSize==3);hostile.posX=5;
  final int[] targetChecks={0};
  Protection.interactHook=new Runnable(){public void run(){targetChecks[0]++;world.loaded=false;}};
  cycle(tile);check(targetChecks[0]==1 && hostile.attacks==0 && bullets.stackSize==3);
  Protection.interactHook=null;world.loaded=true;
  targetChecks[0]=0;Protection.interactHook=new Runnable(){public void run(){targetChecks[0]++;moving.posX=6;}};
  world.time=0;tile.updateEntity();check(targetChecks[0]==1 && hostile.attacks==0);Protection.interactHook=null;hostile.posX=5;
  final boolean[] blocked={false};
  Protection.hook=new Runnable(){public void run(){
   check(!tile.toggleEnabled(player) && !tile.toggleExport(player) && tile.decrStackSize(0,1)==null);
   ItemStack preview=tile.getStackInSlot(0);check(preview!=bullets && preview.stackSize==bullets.stackSize);preview.stackSize=1;
   int dirty=tile.dirty;tile.setOwner(player);check(tile.dirty==dirty);
   check(tile.receiveEnergy(ForgeDirection.UP,50,false)==0);tile.updateEntity();
   boolean a=false,b=false;try{tile.readCustomNBT(new NBTTagCompound(),false);}catch(IllegalStateException expected){a=true;}
   try{tile.readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){b=true;}check(a && b);blocked[0]=true;
  }};
  cycle(tile);Protection.hook=null;
  check(blocked[0] && hostile.attacks==1 && !hostile.bypass && hostile.damage==4 && victim.attacks==0 && passive.attacks==0);
  check(world.sounds==1 && "immersiveengineering:revolverFire".equals(world.lastSound));
  check(bullets.stackSize==2 && tile.getStackInSlot(1).stackSize==1 && tile.getEnergyStored(ForgeDirection.UP)==176);
  NBTTagCompound trace=new NBTTagCompound();trace.setInteger("gunTraceSequence",1);trace.setInteger("gunTraceX",1152);
  World client=new World();client.isRemote=true;TileEntityGunTurretPrototype visual=new TileEntityGunTurretPrototype();visual.worldObj=client;
  client.tile=visual;EntityPlayer cp=new EntityPlayer();cp.worldObj=client;check(visual.canAccessGui(cp));
  visual.setClientGuiEnergy(50000);visual.setClientGuiFlags(15);check(visual.getGuiEnergy()==16000 && visual.getGuiFlags()==15);
  tile.setClientGuiFlags(15);tile.setClientGuiEnergy(5000);check(!tile.isExport() && tile.getGuiEnergy()==176);
  check(!visual.hasClientAim());visual.readCustomNBT(trace,true);check(visual.hasClientAim() && visual.getClientTraceTicks()==5 && Math.abs(visual.getClientTraceX()-4.5)<.01);
  visual.updateEntity();check(visual.getClientTraceTicks()==4);visual.readCustomNBT(trace,true);check(visual.getClientTraceTicks()==4);
  NBTTagCompound invalidTrace=new NBTTagCompound();invalidTrace.setInteger("gunTraceSequence",100);invalidTrace.setInteger("gunTraceX",4097);
  visual.readCustomNBT(invalidTrace,true);check(visual.getClientTraceTicks()==4);
  for(int i=0;i<4;i++)visual.updateEntity();check(visual.getClientTraceTicks()==0 && !visual.hasClientAim());
  float beforeReturn=Math.abs(visual.getVisualYaw(1));check(beforeReturn>1);
  for(int i=0;i<40;i++)visual.updateEntity();check(Math.abs(visual.getVisualYaw(1))<.1);
  final int[] calls={0};
  Protection.hook=new Runnable(){public void run(){if(++calls[0]==8)Protection.denyDamage=true;}};
  cycle(tile);Protection.hook=null;Protection.denyDamage=false;
  check(hostile.attacks==1 && bullets.stackSize==1 && tile.getStackInSlot(1).stackSize==2 && tile.getEnergyStored(ForgeDirection.UP)==96 && world.sounds==1);
  check(!tile.canExtractItem(0,bullets,0) && tile.canExtractItem(1,tile.getStackInSlot(1),0));
  tile.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,64,0));cycle(tile);check(hostile.attacks==1 && bullets.stackSize==1);
  tile.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,1,0));
  NBTTagCompound saved=new NBTTagCompound();tile.writeCustomNBT(saved,false);
  TileEntityGunTurretPrototype restored=new TileEntityGunTurretPrototype();restored.worldObj=world;world.tile=restored;restored.readCustomNBT(saved,false);
  check(!restored.isEnabled() && !restored.isExport() && restored.getStackInSlot(0).stackSize==1 && restored.getStackInSlot(1).stackSize==1 && restored.getEnergyStored(ForgeDirection.UP)==96);
  cycle(restored);check(hostile.attacks==1);
  check(restored.canExtractItem(0,restored.getStackInSlot(0),0));
  check(restored.toggleExport(player));check(restored.extractEnergy(ForgeDirection.DOWN,500,false)==96 && !restored.isEmptyForRemoval());
  restored.decrStackSize(0,64);restored.decrStackSize(1,64);check(restored.isEmptyForRemoval());
  player.inventory.held=new ItemStack(IEContent.itemBullet,2,6);check(restored.exchangeAmmo(player) && restored.getStackInSlot(0).getItemDamage()==6);
  player.inventory.held=null;check(restored.exchangeAmmo(player) && player.getHeldItem().getItemDamage()==6 && restored.getStackInSlot(0)==null);
  player.inventory.held=new ItemStack(IEContent.itemBullet,12,2);
  check(restored.exchangeAmmo(player) && player.getHeldItem()==null && restored.getStackInSlot(0).stackSize==12);
  player.inventory.held=new ItemStack(IEContent.itemBullet,3,3);check(!restored.exchangeAmmo(player) && player.getHeldItem().stackSize==3 && restored.getStackInSlot(0).stackSize==12 && restored.getStackInSlot(0).getItemDamage()==2);
  player.inventory.held=new ItemStack(IEContent.itemBullet,60,2);
  check(restored.exchangeAmmo(player) && player.getHeldItem().stackSize==8 && restored.getStackInSlot(0).stackSize==64);
  check(!restored.exchangeAmmo(player));player.inventory.held=null;
  check(restored.exchangeAmmo(player) && player.getHeldItem().stackSize==64 && restored.getStackInSlot(0)==null);
  player.inventory.held=new ItemStack(IEContent.itemBullet,10,2);
  Protection.deny=true;check(!restored.exchangeAmmo(player) && player.getHeldItem().stackSize==10);Protection.deny=false;
  player.inventory.onSet=new Runnable(){public void run(){check(!restored.exchangeAmmo(player));Protection.deny=true;}};
  check(!restored.exchangeAmmo(player) && player.getHeldItem()==null && restored.getStackInSlot(0)==null);
  player.inventory.onSet=null;Protection.deny=false;
  Protection.deny=false;
  final boolean[] toggledHook={false};
  Protection.interactHook=new Runnable(){public void run(){toggledHook[0]=true;check(!restored.toggleExport(player));}};
  check(restored.toggleExport(player) && toggledHook[0]);Protection.interactHook=null;
  check(restored.receiveEnergy(ForgeDirection.UP,100,false)==100);
  check(restored.toggleExport(player));final Battery battery=new Battery(); player.inventory.held=new ItemStack(battery);
  battery.hook=new Runnable(){public void run(){check(!restored.chargeHeldItem(player));check(!restored.toggleExport(player));}};
  check(restored.chargeHeldItem(player) && player.getHeldItem().energy==100 && restored.isEmptyForRemoval());
  // AP rounds use the same protected hitscan path and consume a casing and RF.
  World apWorld=new World();TileEntityGunTurretPrototype ap=new TileEntityGunTurretPrototype();ap.worldObj=apWorld;apWorld.tile=ap;
  EntityPlayer apPlayer=new EntityPlayer();apPlayer.worldObj=apWorld;ap.setOwner(apPlayer);Monster apTarget=new Monster();apTarget.worldObj=apWorld;apTarget.posX=5;apWorld.entities.add(apTarget);
  ItemStack armorPiercing=new ItemStack(IEContent.itemBullet,2,3);check(ap.isItemValidForSlot(0,armorPiercing));
  armorPiercing.energy=1;check(!ap.isItemValidForSlot(0,armorPiercing));armorPiercing.energy=0;
  ap.setInventorySlotContents(0,armorPiercing);ap.receiveEnergy(ForgeDirection.UP,256,false);apWorld.powered=true;check(ap.toggleEnabled(apPlayer));
  Protection.denyDamage=true;cycle(ap);check(apTarget.attacks==0 && armorPiercing.stackSize==2);Protection.denyDamage=false;
  cycle(ap);check(apTarget.attacks==1 && apTarget.bypass && apTarget.damage==4 && armorPiercing.stackSize==1 && ap.getStackInSlot(1).stackSize==1 && ap.getGuiEnergy()==176);
  // Optional casing delivery targets only the inventory below, with owner checks and reentrancy lock.
  final World ow=new World();final TileEntityGunTurretPrototype outputGun=new TileEntityGunTurretPrototype();outputGun.worldObj=ow;outputGun.yCoord=10;ow.tile=outputGun;
  CasingTarget sink=new CasingTarget();sink.worldObj=ow;sink.yCoord=9;ow.below=sink;final EntityPlayer op=new EntityPlayer();op.worldObj=ow;outputGun.setOwner(op);
  outputGun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,20,0));outputGun.updateEntity();check(sink.stored==null);
  check(outputGun.toggleAutoOutput(op));Protection.deny=true;outputGun.updateEntity();check(sink.stored==null && outputGun.getStackInSlot(1).stackSize==20);Protection.deny=false;
  final int[] safetyChecks={0};Protection.interactHook=new Runnable(){public void run(){safetyChecks[0]++;ow.loaded=false;}};
  outputGun.updateEntity();Protection.interactHook=null;ow.loaded=true;
  check(safetyChecks[0]==1 && sink.stored==null && outputGun.getStackInSlot(1).stackSize==20);
  sink.callback=new Runnable(){public void run(){check(!outputGun.toggleAutoOutput(op) && outputGun.decrStackSize(1,1)==null);}};
  outputGun.updateEntity();check(sink.side==1 && sink.stored.stackSize==16 && outputGun.getStackInSlot(1).stackSize==4);
  sink.callback=null;outputGun.updateEntity();check(sink.stored.stackSize==20 && outputGun.getStackInSlot(1)==null);
  outputGun.setInventorySlotContents(1,new ItemStack(IEContent.itemBullet,8,0));final int[] accessCalls={0};
  Protection.interactHook=new Runnable(){public void run(){if(++accessCalls[0]==7)Protection.deny=true;}};
  outputGun.updateEntity();Protection.interactHook=null;Protection.deny=false;
  check(outputGun.getStackInSlot(1)==null && sink.stored.stackSize==20); // debit-before-write, no unsafe refund
  NBTTagCompound outSave=new NBTTagCompound();outputGun.writeCustomNBT(outSave,false);TileEntityGunTurretPrototype outLoaded=new TileEntityGunTurretPrototype();outLoaded.readCustomNBT(outSave,false);check(outLoaded.isAutoOutput());
  // Animal targeting is explicitly armed in the GUI; players and tamed animals remain excluded.
  World aw=new World();TileEntityGunTurretPrototype ag=new TileEntityGunTurretPrototype();ag.worldObj=aw;aw.tile=ag;
  EntityPlayer animalOperator=new EntityPlayer();animalOperator.worldObj=aw;Object animalGui=new Object();animalOperator.openContainer=animalGui;ag.setOwner(animalOperator);
  net.minecraft.entity.passive.EntityAnimal cow=new net.minecraft.entity.passive.EntityAnimal();cow.worldObj=aw;cow.posX=5;aw.entities.add(cow);
  ag.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,2));ag.receiveEnergy(ForgeDirection.UP,256,false);
  check(!ag.isAttackAnimals() && ag.toggleEnabled(animalOperator));cycle(ag);check(cow.attacks==0 && !ag.toggleAttackAnimals(animalOperator,animalGui));
  check(ag.toggleEnabled(animalOperator));Protection.deny=true;check(!ag.toggleAttackAnimals(animalOperator,animalGui));Protection.deny=false;
  check(!ag.toggleAttackAnimals(animalOperator,new Object()) && ag.toggleAttackAnimals(animalOperator,animalGui) && ag.isAttackAnimals());
  NBTTagCompound animalSave=new NBTTagCompound();ag.writeCustomNBT(animalSave,false);TileEntityGunTurretPrototype ar=new TileEntityGunTurretPrototype();ar.worldObj=aw;aw.tile=ar;ar.readCustomNBT(animalSave,false);
  check(ar.isAttackAnimals() && !ar.isEnabled() && ar.toggleEnabled(animalOperator));cycle(ar);check(cow.attacks==1);
  aw.entities.clear();net.minecraft.entity.passive.EntityTameable pet=new net.minecraft.entity.passive.EntityTameable();pet.tamed=true;pet.worldObj=aw;pet.posX=5;aw.entities.add(pet);
  cycle(ar);check(pet.attacks==0);
  EntityPlayer animalPlayer=new HostilePlayer();animalPlayer.worldObj=aw;animalPlayer.posX=5;aw.entities.clear();aw.entities.add(animalPlayer);cycle(ar);check(animalPlayer.attacks==0);
  // A separate neutral filter is locked while armed and retains name and protection checks.
  World nw=new World();TileEntityGunTurretPrototype ng=new TileEntityGunTurretPrototype();ng.worldObj=nw;nw.tile=ng;
  EntityPlayer no=new EntityPlayer();no.worldObj=nw;Object neutralGui=new Object();no.openContainer=neutralGui;ng.setOwner(no);
  EntityLivingBase neutral=new EntityLivingBase();neutral.worldObj=nw;neutral.posX=5;nw.entities.add(neutral);
  ng.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,2));ng.receiveEnergy(ForgeDirection.UP,256,false);
  check(!ng.isAttackNeutrals() && ng.toggleEnabled(no));cycle(ng);check(neutral.attacks==0 && !ng.toggleAttackNeutrals(no,neutralGui));
  check(ng.toggleEnabled(no));Protection.deny=true;check(!ng.toggleAttackNeutrals(no,neutralGui));Protection.deny=false;
  check(ng.toggleAttackNeutrals(no,neutralGui));NBTTagCompound neutralSave=new NBTTagCompound();ng.writeCustomNBT(neutralSave,false);
  TileEntityGunTurretPrototype nr=new TileEntityGunTurretPrototype();nr.worldObj=nw;nw.tile=nr;nr.readCustomNBT(neutralSave,false);
  check(nr.isAttackNeutrals() && !nr.isEnabled() && nr.toggleEnabled(no));cycle(nr);check(neutral.attacks==1);
  nw.entities.clear();net.minecraft.entity.passive.EntityAnimal protectedAnimal=new net.minecraft.entity.passive.EntityAnimal();protectedAnimal.worldObj=nw;protectedAnimal.posX=5;nw.entities.add(protectedAnimal);
  cycle(nr);check(protectedAnimal.attacks==0);
  nw.entities.clear();HostileAnimal hostileAnimal=new HostileAnimal();hostileAnimal.worldObj=nw;hostileAnimal.posX=5;nw.entities.add(hostileAnimal);cycle(nr);check(hostileAnimal.attacks==0);
  nw.entities.clear();OwnedNeutral ownedNeutral=new OwnedNeutral();ownedNeutral.worldObj=nw;ownedNeutral.posX=5;nw.entities.add(ownedNeutral);cycle(nr);check(ownedNeutral.attacks==0);
  // Named filtering is persistent, bounded and only changes through an authorized open GUI.
  final World fw=new World();final TileEntityGunTurretPrototype filtered=new TileEntityGunTurretPrototype();filtered.worldObj=fw;fw.tile=filtered;
  final EntityPlayer fp=new EntityPlayer();fp.worldObj=fw;final Object gui=new Object();fp.openContainer=gui;filtered.setOwner(fp);
  Monster named=new Monster();named.name="Zombie";named.worldObj=fw;named.posX=5;fw.entities.add(named);
  filtered.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,4,2));filtered.receiveEnergy(ForgeDirection.UP,256,false);
  check(!filtered.editTargetName(fp," Zombie",true,gui) && !filtered.editTargetName(fp,"",true,gui));
  check(!filtered.editTargetName(fp," x\n",true,gui) && !filtered.editTargetName(fp,"\u00a7cZombie",true,gui) && !filtered.editTargetName(fp,"\uD83D",true,gui));
  check(filtered.editTargetName(fp,"Зомби 雪 \uD83D\uDC7E",true,gui));check(!filtered.editTargetName(fp,"зомби 雪 \uD83D\uDC7E",true,gui));
  NBTTagCompound unicodeSave=new NBTTagCompound();filtered.writeCustomNBT(unicodeSave,false);TileEntityGunTurretPrototype unicodeReload=new TileEntityGunTurretPrototype();unicodeReload.readCustomNBT(unicodeSave,false);check(unicodeReload.getTargetNames()[0].equals("Зомби 雪 \uD83D\uDC7E"));
  check(filtered.editTargetName(fp,"зомби 雪 \uD83D\uDC7E",false,gui));
  check(filtered.editTargetName(fp,"@zombie",true,gui));
  NBTTagCompound idSave=new NBTTagCompound();filtered.writeCustomNBT(idSave,false);
  TileEntityGunTurretPrototype idReload=new TileEntityGunTurretPrototype();idReload.worldObj=fw;fw.tile=idReload;idReload.readCustomNBT(idSave,false);
  check(idReload.toggleEnabled(fp));cycle(idReload);check(named.attacks==0);check(idReload.toggleEnabled(fp));
  // Old NBT entries starting with @ remain literal display names, not new registry filters.
  idSave.setBoolean("gunTargetId0",false);TileEntityGunTurretPrototype oldId=new TileEntityGunTurretPrototype();oldId.worldObj=fw;fw.tile=oldId;oldId.readCustomNBT(idSave,false);
  check(oldId.toggleEnabled(fp));cycle(oldId);check(named.attacks==1);check(oldId.toggleEnabled(fp));
  fw.tile=filtered;named.attacks=0;
  check(filtered.toggleEnabled(fp));cycle(filtered);check(named.attacks==0);check(filtered.toggleEnabled(fp));
  check(filtered.editTargetName(fp,"@Zombie",false,gui));
  check(filtered.editTargetName(fp,"Zombie",true,gui) && !filtered.editTargetName(fp,"zombie",true,gui));
  check(filtered.toggleEnabled(fp));cycle(filtered);check(named.attacks==0 && filtered.getGuiEnergy()==256);
  check(!filtered.toggleWhitelist(fp,gui) && !filtered.editTargetName(fp,"Zombie",false,gui));
  check(filtered.toggleEnabled(fp) && filtered.toggleWhitelist(fp,gui));
  NBTTagCompound filterSave=new NBTTagCompound();filtered.writeCustomNBT(filterSave,false);
  TileEntityGunTurretPrototype loadedFilter=new TileEntityGunTurretPrototype();loadedFilter.worldObj=fw;fw.tile=loadedFilter;loadedFilter.readCustomNBT(filterSave,false);
  check(loadedFilter.isWhitelist() && loadedFilter.getTargetNames().length==1 && !loadedFilter.isEnabled());
  check(loadedFilter.toggleEnabled(fp));cycle(loadedFilter);check(named.attacks==1 && loadedFilter.getGuiEnergy()==176);
  check(loadedFilter.toggleEnabled(fp));fp.openContainer=null;check(!loadedFilter.editTargetName(fp,"Zombie",false,gui));fp.openContainer=gui;
  Protection.interactHook=new Runnable(){public void run(){fp.openContainer=null;}};
  check(!loadedFilter.editTargetName(fp,"Zombie",false,gui));Protection.interactHook=null;fp.openContainer=gui;
  check(loadedFilter.editTargetName(fp,"zombie",false,gui));check(loadedFilter.toggleEnabled(fp));cycle(loadedFilter);check(named.attacks==1);
  check(loadedFilter.toggleEnabled(fp));for(int i=0;i<16;i++)check(loadedFilter.editTargetName(fp,"mob"+i,true,gui));
  check(!loadedFilter.editTargetName(fp,"overflow",true,gui));
  NBTTagCompound fullSave=new NBTTagCompound();loadedFilter.writeCustomNBT(fullSave,false);TileEntityGunTurretPrototype fullReload=new TileEntityGunTurretPrototype();fullReload.readCustomNBT(fullSave,false);check(fullReload.getTargetNames().length==16 && fullReload.getTargetNames()[15].equals("mob15"));
  NBTTagCompound corrupt=new NBTTagCompound();loadedFilter.writeCustomNBT(corrupt,false);corrupt.setInteger("gunTargetCount",999999);corrupt.setString("gunTarget0"," invalid");corrupt.setString("gunTarget1","mob2");
  loadedFilter.readCustomNBT(corrupt,false);check(loadedFilter.getTargetNames().length<=15 && loadedFilter.isWhitelist());
  // Range can be reduced without widening the original footprint; it survives reload but arming does not.
  World rw=new World();TileEntityGunTurretPrototype ranged=new TileEntityGunTurretPrototype();ranged.worldObj=rw;rw.tile=ranged;
  EntityPlayer operator=new EntityPlayer();operator.worldObj=rw;ranged.setOwner(operator);Monster far=new Monster();far.worldObj=rw;far.posX=12;rw.entities.add(far);
  ranged.setInventorySlotContents(0,new ItemStack(IEContent.itemBullet,2,2));ranged.receiveEnergy(ForgeDirection.UP,256,false);
  Protection.deny=true;check(!ranged.toggleRange(operator));Protection.deny=false;
  check(ranged.toggleRange(operator) && ranged.isShortRange() && ranged.toggleEnabled(operator));cycle(ranged);check(far.attacks==0 && ranged.getEnergyStored(ForgeDirection.UP)==256);
  NBTTagCompound rangeSave=new NBTTagCompound();ranged.writeCustomNBT(rangeSave,false);TileEntityGunTurretPrototype rangeReload=new TileEntityGunTurretPrototype();rangeReload.worldObj=rw;rw.tile=rangeReload;rangeReload.readCustomNBT(rangeSave,false);
  check(rangeReload.isShortRange() && !rangeReload.isEnabled());check(rangeReload.toggleRange(operator) && !rangeReload.isShortRange() && rangeReload.toggleEnabled(operator));cycle(rangeReload);check(far.attacks==1 && rangeReload.getEnergyStored(ForgeDirection.UP)==176);
  // Inversion requires a disarmed, authorized player and survives reload without arming.
  check(!rangeReload.toggleRedstoneInverted(operator));check(rangeReload.toggleEnabled(operator));
  Protection.deny=true;check(!rangeReload.toggleRedstoneInverted(operator));Protection.deny=false;
  check(rangeReload.toggleRedstoneInverted(operator) && rangeReload.isRedstoneInverted());
  NBTTagCompound invertedSave=new NBTTagCompound();rangeReload.writeCustomNBT(invertedSave,false);
  TileEntityGunTurretPrototype inverted=new TileEntityGunTurretPrototype();inverted.worldObj=rw;rw.tile=inverted;inverted.readCustomNBT(invertedSave,false);
  check(inverted.isRedstoneInverted() && !inverted.isEnabled());cycle(inverted);check(far.attacks==1);
  check(inverted.toggleEnabled(operator));rw.powered=true;cycle(inverted);check(far.attacks==1);
  rw.powered=false;cycle(inverted);check(far.attacks==2 && inverted.getEnergyStored(ForgeDirection.UP)==96);


 }
}
