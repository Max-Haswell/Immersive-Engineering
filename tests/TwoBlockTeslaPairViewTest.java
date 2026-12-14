import blusunrize.immersiveengineering.client.render.TeslaPairView;
import blusunrize.immersiveengineering.client.render.TurretPairView;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;

public final class TwoBlockTeslaPairViewTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  for(int direction=0;direction<6;direction++){
   TwoBlockWorldPlacementIntegrationTest.Ops pair=new TwoBlockWorldPlacementIntegrationTest.Ops(false,direction);
   IEContent.blockTeslaCoilPrototype=pair.base;IEContent.blockTwoBlockMachineDummy=pair.dummy;
   check(new TwoBlockPlacementTransaction().place(pair)==TwoBlockPlacementTransaction.Result.PLACED);
   check(TeslaPairView.layout(pair.masterTile)!=null && TeslaPairView.layout(pair.dummyTile)!=null);
   check(TeslaPairView.layout(pair.masterTile).facing()==direction);
   pair.world.loaded=false;check(TeslaPairView.layout(pair.masterTile)==null && TeslaPairView.layout(pair.dummyTile)==null);pair.world.loaded=true;
   Block saved=IEContent.blockTeslaCoilPrototype;IEContent.blockTeslaCoilPrototype=new Block();
   check(TeslaPairView.layout(pair.masterTile)==null && TeslaPairView.layout(pair.dummyTile)==null);IEContent.blockTeslaCoilPrototype=saved;
   ((FakeMaster)pair.masterTile).stored=10;check(TeslaPairView.layout(pair.dummyTile)!=null);
   TileEntity original=pair.dummyTile;pair.world.tiles.remove(TwoBlockWorldPlacementIntegrationTest.PairWorld.key(original.xCoord,original.yCoord,original.zCoord));
   check(TeslaPairView.layout(pair.masterTile)==null && TeslaPairView.layout(original)==null);
  }
  for(int direction=2;direction<=5;direction++) {
   TwoBlockWorldPlacementIntegrationTest.Ops turret=new TwoBlockWorldPlacementIntegrationTest.Ops(true,direction);
   IEContent.blockTwoBlockMachineDummy=turret.dummy;IEContent.blockTeslaCoilPrototype=turret.base;IEContent.blockGunTurretPrototype=turret.base;
   check(new TwoBlockPlacementTransaction().place(turret)==TwoBlockPlacementTransaction.Result.PLACED);
   check(TeslaPairView.layout(turret.masterTile)==null && TeslaPairView.layout(turret.dummyTile)==null && TeslaPairView.layout(null)==null);
   check(TurretPairView.layout(turret.masterTile)!=null && TurretPairView.layout(turret.dummyTile)!=null);
   check(TurretPairView.layout(turret.masterTile).facing()==direction && TurretPairView.layout(null)==null);
   turret.world.loaded=false;check(TurretPairView.layout(turret.masterTile)==null);turret.world.loaded=true;
   Block saved=IEContent.blockGunTurretPrototype;IEContent.blockGunTurretPrototype=new Block();
   check(TurretPairView.layout(turret.masterTile)==null);IEContent.blockGunTurretPrototype=saved;
   turret.world.tiles.remove(TwoBlockWorldPlacementIntegrationTest.PairWorld.key(turret.dummyTile.xCoord,turret.dummyTile.yCoord,turret.dummyTile.zCoord));
   check(TurretPairView.layout(turret.masterTile)==null && TurretPairView.layout(turret.dummyTile)==null);
  }
 }
}
