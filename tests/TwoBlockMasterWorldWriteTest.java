import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public final class TwoBlockMasterWorldWriteTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static TwoBlockMachineLink link(boolean turret){return TwoBlockMachineLink.create(new UUID(7,8),turret,false,2,15,70,0,256);}
 static TwoBlockMasterWorldWrite.Outcome put(World w,Block b,boolean turret){return TwoBlockMasterWorldWrite.install(w,b,link(turret));}
 public static void main(String[] args){
  for(int kind=0;kind<2;kind++){
   boolean turret=kind==1;Block block=turret?new BlockGunTurretPrototype():new BlockTeslaCoil();World w=new World();
   TwoBlockMasterWorldWrite.Outcome result=put(w,block,turret);check(result.result==TwoBlockMasterWorldWrite.Result.INSTALLED && result.receipt!=null);
   FakeMaster tile=(FakeMaster)w.tile;check(!tile.hasOwner() && tile.isEmptyForRemoval() && tile.getTwoBlockMachineLink().samePart(link(turret)) && tile.dirty==1);
   check(put(w,block,turret).result==TwoBlockMasterWorldWrite.Result.REJECTED);
   check(result.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.RESTORED && w.current==Blocks.air && w.tile==null);
   check(result.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.NOT_OWNED);
   World foreign=new World();TwoBlockMasterWorldWrite.Outcome installed=put(foreign,block,turret);((FakeMaster)foreign.tile).stored=12;
   check(installed.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.NOT_OWNED && ((FakeMaster)foreign.tile).stored==12);
   World owner=new World();TwoBlockMasterWorldWrite.Outcome owned=put(owner,block,turret);((FakeMaster)owner.tile).owned=true;
   check(owned.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.NOT_OWNED && owner.tile!=null);
   World config=new World();TwoBlockMasterWorldWrite.Outcome configReceipt=put(config,block,turret);((FakeMaster)config.tile).extra=1;
   check(configReceipt.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.NOT_OWNED && config.tile!=null);
   World unloaded=new World();TwoBlockMasterWorldWrite.Outcome unloadedReceipt=put(unloaded,block,turret);unloaded.loaded=false;
   check(unloadedReceipt.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.NOT_OWNED && unloaded.setCalls==1);
   World ambiguous=new World();ambiguous.onSet=new Runnable(){public void run(){if(block instanceof BlockTeslaCoil)((BlockTeslaCoil)block).createNewTileEntity(ambiguous,0);else ((BlockGunTurretPrototype)block).createNewTileEntity(ambiguous,0);}};
   check(put(ambiguous,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN && ((FakeMaster)ambiguous.tile).getTwoBlockMachineLink()==null);
   World rollbackFail=new World();TwoBlockMasterWorldWrite.Outcome fail=put(rollbackFail,block,turret);rollbackFail.failSet=true;
   check(fail.receipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.UNCERTAIN && rollbackFail.current==Blocks.air);
   World noSpace=new World();noSpace.collision=false;check(put(noSpace,block,turret).result==TwoBlockMasterWorldWrite.Result.REJECTED && noSpace.setCalls==0);
   World blocked=new World();blocked.loaded=false;check(put(blocked,block,turret).result==TwoBlockMasterWorldWrite.Result.REJECTED);
   World failure=new World();failure.failSet=true;check(put(failure,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN && failure.tile!=null);
   World thrown=new World();thrown.throwSet=true;check(put(thrown,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN);
   World modified=new World();modified.onSet=new Runnable(){public void run(){((FakeMaster)modified.tile).owned=true;}};
   check(put(modified,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN && ((FakeMaster)modified.tile).owned);
   World badData=new World();badData.onUpdate=new Runnable(){public void run(){((FakeMaster)badData.tile).stored=1;}};
   check(put(badData,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN && ((FakeMaster)badData.tile).stored==1);
   World swapped=new World();FakeMaster alien=turret?new TileEntityGunTurretPrototype():new TileEntityTeslaCoil();
   swapped.onSet=new Runnable(){public void run(){alien.setWorldObj(swapped);alien.xCoord=15;alien.yCoord=70;swapped.tile=alien;}};
   check(put(swapped,block,turret).result==TwoBlockMasterWorldWrite.Result.UNCERTAIN && swapped.tile==alien && alien.getTwoBlockMachineLink()==null);
  }
  check(put(new World(),new BlockTeslaCoil(),true).result==TwoBlockMasterWorldWrite.Result.REJECTED);
  World nested=new World();BlockTeslaCoil base=new BlockTeslaCoil();BlockTwoBlockMachineDummy aux=new BlockTwoBlockMachineDummy();
  TwoBlockMachineLink dummy=TwoBlockMachineLink.create(new UUID(7,8),false,true,2,15,70,0,256);final boolean[] rejected={false};
  nested.onSet=new Runnable(){public void run(){rejected[0]=TwoBlockDummyWorldWrite.install(new World(),aux,dummy)==TwoBlockDummyWorldWrite.Result.REJECTED;}};
  check(put(nested,base,false).result==TwoBlockMasterWorldWrite.Result.INSTALLED && rejected[0]);
  World nestedDummy=new World();final boolean[] rejectedMaster={false};nestedDummy.onSet=new Runnable(){public void run(){rejectedMaster[0]=put(new World(),base,false).result==TwoBlockMasterWorldWrite.Result.REJECTED;}};
  check(TwoBlockDummyWorldWrite.install(nestedDummy,aux,dummy)==TwoBlockDummyWorldWrite.Result.INSTALLED && rejectedMaster[0]);
 }
}
