import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class TwoBlockDummyWorldWriteTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static final TwoBlockMachineLink LINK=TwoBlockMachineLink.create(new UUID(3,4),false,true,5,15,70,0,256);
 static final TwoBlockMachineLink BASE=TwoBlockMachineLink.create(new UUID(3,4),false,false,5,15,70,0,256);
 static TwoBlockDummyWorldWrite.Result put(World w,BlockTwoBlockMachineDummy b){return TwoBlockDummyWorldWrite.install(w,b,LINK);}
 static void expect(TwoBlockDummyWorldWrite.Result a,TwoBlockDummyWorldWrite.Result b){check(a==b);}
 public static void main(String[] args){
  BlockTwoBlockMachineDummy block=new BlockTwoBlockMachineDummy();World ok=new World();
  expect(put(ok,block),TwoBlockDummyWorldWrite.Result.INSTALLED);check(ok.setCalls==1 && ok.updates==1 && ok.tile instanceof TileEntityTwoBlockMachineDummy);
  check(((TileEntityTwoBlockMachineDummy)ok.tile).getTwoBlockMachineLink().samePart(LINK) && ok.tile.dirty==1);
  expect(put(ok,block),TwoBlockDummyWorldWrite.Result.REJECTED);check(ok.setCalls==1);
  expect(TwoBlockDummyWorldWrite.install(new World(),block,BASE),TwoBlockDummyWorldWrite.Result.REJECTED);
  expect(TwoBlockDummyWorldWrite.install(null,block,LINK),TwoBlockDummyWorldWrite.Result.REJECTED);
  World remote=new World();remote.isRemote=true;expect(put(remote,block),TwoBlockDummyWorldWrite.Result.REJECTED);
  World occupied=new World();occupied.current=block;expect(put(occupied,block),TwoBlockDummyWorldWrite.Result.REJECTED);check(occupied.setCalls==0);
  World tile=new World();tile.tile=new TileEntityTwoBlockMachineDummy();expect(put(tile,block),TwoBlockDummyWorldWrite.Result.REJECTED);
  World metadata=new World();metadata.meta=1;expect(put(metadata,block),TwoBlockDummyWorldWrite.Result.REJECTED);
  World unloaded=new World();unloaded.loaded=false;expect(put(unloaded,block),TwoBlockDummyWorldWrite.Result.REJECTED);
  World collision=new World();collision.collision=false;expect(put(collision,block),TwoBlockDummyWorldWrite.Result.REJECTED);check(collision.setCalls==0);
  World changed=new World();changed.onCollision=new Runnable(){public void run(){changed.current=block;}};
  expect(put(changed,block),TwoBlockDummyWorldWrite.Result.REJECTED);check(changed.setCalls==0);
  World failure=new World();failure.failSet=true;expect(put(failure,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);check(failure.current==block && failure.tile!=null);
  World thrown=new World();thrown.throwSet=true;expect(put(thrown,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);check(thrown.current==block);
  World replacement=new World();TileEntityTwoBlockMachineDummy foreign=new TileEntityTwoBlockMachineDummy();
  NBTTagCompound foreignTag=new NBTTagCompound();foreignTag.setInteger("IETwoBlockLink",9);foreign.readCustomNBT(foreignTag,false);
  replacement.onSet=new Runnable(){public void run(){foreign.setWorldObj(replacement);foreign.xCoord=16;foreign.yCoord=70;replacement.tile=foreign;}};
  expect(put(replacement,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);NBTTagCompound copy=new NBTTagCompound();foreign.writeCustomNBT(copy,false);check(copy.getInteger("IETwoBlockLink")==9);
  World ambiguous=new World();ambiguous.onSet=new Runnable(){public void run(){block.createNewTileEntity(ambiguous,0);}};
  expect(put(ambiguous,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);check(((TileEntityTwoBlockMachineDummy)ambiguous.tile).getTwoBlockMachineLink()==null);
  World lateCollision=new World();lateCollision.onCollision=new Runnable(){public void run(){if(lateCollision.collisionCalls==2)lateCollision.collision=false;}};
  expect(put(lateCollision,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);check(lateCollision.tile!=null);
  World nested=new World();final boolean[] rejected={false};nested.onSet=new Runnable(){public void run(){rejected[0]=put(new World(),block)==TwoBlockDummyWorldWrite.Result.REJECTED;}};
  expect(put(nested,block),TwoBlockDummyWorldWrite.Result.INSTALLED);check(rejected[0]);
  World after=new World();expect(put(after,block),TwoBlockDummyWorldWrite.Result.INSTALLED);
  World changedData=new World();changedData.onUpdate=new Runnable(){public void run(){
   NBTTagCompound n=new NBTTagCompound();LINK.write(n);n.getCompoundTag("IETwoBlockLink").setInteger("foreign",1);
   ((TileEntityTwoBlockMachineDummy)changedData.tile).readCustomNBT(n,false);
  }};
  expect(put(changedData,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);
  World rollbackWorld=new World();TwoBlockDummyWorldWrite.Outcome placed=TwoBlockDummyWorldWrite.installWithReceipt(rollbackWorld,block,LINK);
  check(placed.result==TwoBlockDummyWorldWrite.Result.INSTALLED && placed.receipt!=null);
  check(placed.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.RESTORED && rollbackWorld.current==Blocks.air && rollbackWorld.tile==null);
  check(placed.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.NOT_OWNED);
  World swapped=new World();TwoBlockDummyWorldWrite.Outcome swap=TwoBlockDummyWorldWrite.installWithReceipt(swapped,block,LINK);
  TileEntityTwoBlockMachineDummy swappedTile=new TileEntityTwoBlockMachineDummy();swappedTile.setWorldObj(swapped);swappedTile.xCoord=16;swappedTile.yCoord=70;swapped.tile=swappedTile;
  check(swap.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.NOT_OWNED && swapped.tile==swappedTile);
  World extra=new World();TwoBlockDummyWorldWrite.Outcome extraPlaced=TwoBlockDummyWorldWrite.installWithReceipt(extra,block,LINK);
  NBTTagCompound edited=new NBTTagCompound();LINK.write(edited);edited.getCompoundTag("IETwoBlockLink").setInteger("other",5);((TileEntityTwoBlockMachineDummy)extra.tile).readCustomNBT(edited,false);
  check(extraPlaced.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.NOT_OWNED && extra.current==block);
  World unloadRollback=new World();TwoBlockDummyWorldWrite.Outcome unloadPlaced=TwoBlockDummyWorldWrite.installWithReceipt(unloadRollback,block,LINK);unloadRollback.loaded=false;
  check(unloadPlaced.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.NOT_OWNED && unloadRollback.current==block);
  World failedRollback=new World();TwoBlockDummyWorldWrite.Outcome failedPlaced=TwoBlockDummyWorldWrite.installWithReceipt(failedRollback,block,LINK);failedRollback.failSet=true;
  check(failedPlaced.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.UNCERTAIN && failedRollback.current==Blocks.air);
  World thrownRollback=new World();TwoBlockDummyWorldWrite.Outcome thrownPlaced=TwoBlockDummyWorldWrite.installWithReceipt(thrownRollback,block,LINK);thrownRollback.throwSet=true;
  check(thrownPlaced.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.UNCERTAIN && thrownRollback.current==Blocks.air);
  World replacementRollback=new World();TwoBlockDummyWorldWrite.Outcome replacementPlaced=TwoBlockDummyWorldWrite.installWithReceipt(replacementRollback,block,LINK);
  replacementRollback.onSet=new Runnable(){public void run(){replacementRollback.current=block;}};
  check(replacementPlaced.receipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.UNCERTAIN && replacementRollback.current==block);
  World updateThrow=new World();updateThrow.onUpdate=new Runnable(){public void run(){throw new IllegalStateException();}};
  expect(put(updateThrow,block),TwoBlockDummyWorldWrite.Result.UNCERTAIN);
 }
}
