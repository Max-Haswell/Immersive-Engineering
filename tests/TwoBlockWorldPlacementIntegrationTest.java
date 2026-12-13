import java.util.*;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** End-to-end policy + actual write helpers with a fake world; not a player placement adapter. */
public final class TwoBlockWorldPlacementIntegrationTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class PairWorld extends World {
  final Map<String,Block> blocks=new HashMap<String,Block>();final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();
  boolean failDummy,replaceBase;String baseKey;Block foreign=new Block();
  static String key(int x,int y,int z){return x+","+y+","+z;}
  @Override public Block getBlock(int x,int y,int z){Block b=blocks.get(key(x,y,z));return b==null?Blocks.air:b;}
  @Override public int getBlockMetadata(int x,int y,int z){return 0;}
  @Override public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
  @Override public boolean setBlock(int x,int y,int z,Block b,int meta,int flags){
   String key=key(x,y,z);setCalls++;
   if(b==Blocks.air){blocks.remove(key);tiles.remove(key);return true;}
   TileEntity t=b instanceof BlockTeslaCoil?((BlockTeslaCoil)b).createNewTileEntity(this,meta):b instanceof BlockGunTurretPrototype?((BlockGunTurretPrototype)b).createNewTileEntity(this,meta):((BlockTwoBlockMachineDummy)b).createNewTileEntity(this,meta);
   t.setWorldObj(this);t.xCoord=x;t.yCoord=y;t.zCoord=z;blocks.put(key,b);tiles.put(key,t);
   if(b instanceof BlockTwoBlockMachineDummy && replaceBase){blocks.put(baseKey,foreign);tiles.remove(baseKey);}
   return !(b instanceof BlockTwoBlockMachineDummy && failDummy);
  }
 }
 static class Ops implements TwoBlockPlacementTransaction.Operations {
  final PairWorld world=new PairWorld();final Block base;final BlockTwoBlockMachineDummy dummy=new BlockTwoBlockMachineDummy();
  final TwoBlockMachineLink a,b;TwoBlockMasterWorldWrite.Receipt masterReceipt;TwoBlockDummyWorldWrite.Receipt dummyReceipt;
  TileEntity masterTile,dummyTile;int permissionCalls,denyAt=-1;
  Ops(boolean turret,int dir){UUID id=UUID.randomUUID();base=turret?new BlockGunTurretPrototype():new BlockTeslaCoil();
   a=TwoBlockMachineLink.create(id,turret,false,dir,15,70,0,256);b=TwoBlockMachineLink.create(id,turret,true,dir,15,70,0,256);world.baseKey=PairWorld.key(15,70,0);}
  boolean cell(TwoBlockMachineLink link,Block block,TileEntity tile,boolean placed){
   TwoBlockMachineLayout.Position p=link.position();Block found=world.getBlock(p.x,p.y,p.z);TileEntity t=world.getTileEntity(p.x,p.y,p.z);
   return placed?found==block && t==tile && t instanceof TwoBlockMachinePart && link.samePart(((TwoBlockMachinePart)t).getTwoBlockMachineLink()):found==Blocks.air && t==null;
  }
  public boolean valid(int mask){return cell(a,base,masterTile,(mask&1)!=0) && cell(b,dummy,dummyTile,(mask&2)!=0);}
  public boolean permitted(int part){return ++permissionCalls!=denyAt;}
  public boolean place(int part){
   if(part==0){TwoBlockMasterWorldWrite.Outcome o=TwoBlockMasterWorldWrite.install(world,base,a);masterReceipt=o.receipt;
    if(o.result==TwoBlockMasterWorldWrite.Result.INSTALLED){TwoBlockMachineLayout.Position p=a.position();masterTile=world.getTileEntity(p.x,p.y,p.z);return true;}return false;}
   TwoBlockDummyWorldWrite.Outcome o=TwoBlockDummyWorldWrite.installWithReceipt(world,dummy,b);dummyReceipt=o.receipt;
   if(o.result==TwoBlockDummyWorldWrite.Result.INSTALLED){TwoBlockMachineLayout.Position p=b.position();dummyTile=world.getTileEntity(p.x,p.y,p.z);return true;}return false;
  }
  public boolean finish(){return TwoBlockMachineResolver.partner(world,base,dummy,masterTile)==dummyTile && TwoBlockMachineResolver.partner(world,dummy,base,dummyTile)==masterTile;}
  public boolean rollback(int part){
   if(part==0)return masterReceipt==null?cell(a,base,null,false):masterReceipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.RESTORED;
   return dummyReceipt==null?cell(b,dummy,null,false):dummyReceipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.RESTORED;
  }
 }
 static class RemoveOps implements TwoBlockRemovalTransaction.Operations {
  final Ops placed;int checks,denyAt=-1,drops;boolean dropOk=true;
  RemoveOps(Ops placed){this.placed=placed;}
  public boolean valid(int mask){return placed.valid(mask) && (((mask&1)==0) || ((FakeMaster)placed.masterTile).isEmptyForRemoval());}
  public boolean permitted(int part){return ++checks!=denyAt;}
  public boolean remove(int part){return placed.rollback(part);}
  public boolean drop(){drops++;return dropOk;}
 }
 public static void main(String[] args){
  for(int kind=0;kind<2;kind++)for(int dir=kind==1?2:0;dir<6;dir++){
   Ops ok=new Ops(kind==1,dir);check(new TwoBlockPlacementTransaction().place(ok)==TwoBlockPlacementTransaction.Result.PLACED && ok.valid(3));
   check(!((FakeMaster)ok.masterTile).hasOwner());
  }
  Ops teardown=new Ops(false,5);check(new TwoBlockPlacementTransaction().place(teardown)==TwoBlockPlacementTransaction.Result.PLACED);
  RemoveOps remove=new RemoveOps(teardown);check(new TwoBlockRemovalTransaction().remove(remove,true)==TwoBlockRemovalTransaction.Result.REMOVED && remove.drops==1 && teardown.valid(0));
  Ops creative=new Ops(true,2);check(new TwoBlockPlacementTransaction().place(creative)==TwoBlockPlacementTransaction.Result.PLACED);
  RemoveOps noDrop=new RemoveOps(creative);check(new TwoBlockRemovalTransaction().remove(noDrop,false)==TwoBlockRemovalTransaction.Result.REMOVED && noDrop.drops==0 && creative.valid(0));
  Ops full=new Ops(false,5);check(new TwoBlockPlacementTransaction().place(full)==TwoBlockPlacementTransaction.Result.PLACED);((FakeMaster)full.masterTile).stored=20;
  RemoveOps noLoss=new RemoveOps(full);check(new TwoBlockRemovalTransaction().remove(noLoss,true)==TwoBlockRemovalTransaction.Result.REJECTED && noLoss.drops==0 && full.world.getBlock(15,70,0)==full.base);
  Ops deniedRemoval=new Ops(false,5);check(new TwoBlockPlacementTransaction().place(deniedRemoval)==TwoBlockPlacementTransaction.Result.PLACED);
  RemoveOps deniedMid=new RemoveOps(deniedRemoval);deniedMid.denyAt=3;
  check(new TwoBlockRemovalTransaction().remove(deniedMid,true)==TwoBlockRemovalTransaction.Result.UNCERTAIN && deniedMid.drops==0 && deniedRemoval.world.getBlock(15,70,0)==deniedRemoval.base && deniedRemoval.world.getBlock(16,70,0)==Blocks.air);
  Ops dropFailure=new Ops(false,5);check(new TwoBlockPlacementTransaction().place(dropFailure)==TwoBlockPlacementTransaction.Result.PLACED);
  RemoveOps deniedDrop=new RemoveOps(dropFailure);deniedDrop.dropOk=false;
  check(new TwoBlockRemovalTransaction().remove(deniedDrop,true)==TwoBlockRemovalTransaction.Result.UNCERTAIN && deniedDrop.drops==1 && dropFailure.valid(0));
  Ops deniedEarly=new Ops(false,5);deniedEarly.denyAt=1;check(new TwoBlockPlacementTransaction().place(deniedEarly)==TwoBlockPlacementTransaction.Result.REJECTED && deniedEarly.world.setCalls==0);
  Ops deniedMaster=new Ops(false,5);deniedMaster.denyAt=3;check(new TwoBlockPlacementTransaction().place(deniedMaster)==TwoBlockPlacementTransaction.Result.REJECTED && deniedMaster.valid(0));
  Ops deniedDummy=new Ops(false,5);deniedDummy.denyAt=5;check(new TwoBlockPlacementTransaction().place(deniedDummy)==TwoBlockPlacementTransaction.Result.REJECTED && deniedDummy.valid(0));
  Ops failed=new Ops(false,5);failed.world.failDummy=true;check(new TwoBlockPlacementTransaction().place(failed)==TwoBlockPlacementTransaction.Result.UNCERTAIN);
  check(failed.world.getBlock(15,70,0)==Blocks.air && failed.world.getBlock(16,70,0)==failed.dummy);
  Ops replaced=new Ops(false,5);replaced.world.replaceBase=true;check(new TwoBlockPlacementTransaction().place(replaced)==TwoBlockPlacementTransaction.Result.UNCERTAIN);
  check(replaced.world.getBlock(15,70,0)==replaced.world.foreign && replaced.world.getBlock(16,70,0)==Blocks.air);
 }
}
