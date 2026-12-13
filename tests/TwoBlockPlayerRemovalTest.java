package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.ForgeHooks;

public final class TwoBlockPlayerRemovalTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Setup {
  final TwoBlockPlayerPlacementTest.PairWorld world=new TwoBlockPlayerPlacementTest.PairWorld();
  final EntityPlayerMP player=new EntityPlayerMP();final ItemStack stack=new ItemStack();final Block base;
  final BlockTwoBlockMachineDummy dummy=new BlockTwoBlockMachineDummy();final TwoBlockMachineLayout layout;
  Setup(boolean turret,int direction){
   Protection.x=Protection.y=Protection.z=999;Protection.calls=0;Protection.hook=null;Protection.fail=false;
   ForgeHooks.cancel=ForgeHooks.fail=false;ForgeHooks.calls=0;ForgeHooks.hook=null;
   base=turret?new BlockGunTurretPrototype():new BlockTeslaCoil();
   IEContent.blockGunTurretPrototype=turret?base:null;IEContent.blockTeslaCoilPrototype=turret?null:base;IEContent.blockTwoBlockMachineDummy=dummy;
   layout=turret?TwoBlockMachineLayout.turret(15,70,0,direction,256):TwoBlockMachineLayout.tesla(15,70,0,direction,256);
   player.worldObj=world;player.held=stack;stack.item=Item.getItemFromBlock(base);
   check(TwoBlockPlayerPlacement.begin(world,player,stack,layout,base,dummy,1).result==TwoBlockPlayerPlacement.Result.READY);
  }
  TwoBlockMachineLayout.Position end(){return layout.dummy();}
  boolean remove(boolean auxiliary,boolean harvest){TwoBlockMachineLayout.Position p=auxiliary?end():layout.base();return TwoBlockPlayerRemoval.remove(world,player,p.x,p.y,p.z,harvest);}
  boolean allAir(){TwoBlockMachineLayout.Position p=end();return world.getBlock(15,70,0)==Blocks.air && world.getBlock(p.x,p.y,p.z)==Blocks.air;}
 }
 public static void main(String[] args){
  for(int kind=0;kind<2;kind++)for(int dir=kind==1?2:0;dir<6;dir++)for(int side=0;side<2;side++){
   Setup s=new Setup(kind==1,dir);TwoBlockMachineLayout.Position p=s.end();
   check(s.dummy.getPlayerRelativeBlockHardness(s.player,s.world,p.x,p.y,p.z)==.25f);
   check(s.remove(side==1,true) && s.allAir() && ForgeHooks.calls==1 && s.base.drops==(side==1?1:0));
   check(ForgeHooks.x==(side==1?15:p.x) && ForgeHooks.y==(side==1?70:p.y) && ForgeHooks.z==(side==1?0:p.z));
   check(!s.remove(side==1,true) && s.base.drops==(side==1?1:0));
  }
  Setup creative=new Setup(false,5);creative.player.capabilities.isCreativeMode=true;
  check(creative.remove(true,true) && creative.allAir() && creative.base.drops==0);
  Setup noHarvest=new Setup(false,5);check(noHarvest.remove(true,false) && noHarvest.base.drops==0);
  Setup blocked=new Setup(false,5);Protection.x=16;Protection.y=70;Protection.z=0;
  check(!blocked.remove(false,true) && !blocked.allAir() && blocked.base.drops==0);
  Setup cancelled=new Setup(false,5);ForgeHooks.cancel=true;
  check(!cancelled.remove(true,true) && !cancelled.allAir() && cancelled.base.drops==0);
  Setup exception=new Setup(false,5);ForgeHooks.fail=true;
  check(!exception.remove(true,true) && !exception.allAir());
  Setup full=new Setup(true,2);((FakeMaster)full.world.getTileEntity(15,70,0)).stored=1;
  check(!full.remove(true,true) && ForgeHooks.calls==0 && full.base.drops==0);
  Setup switched=new Setup(false,5);ForgeHooks.hook=new Runnable(){public void run(){switched.stack.tag++;}};
  check(!switched.remove(true,true) && !switched.allAir());
  Setup foreign=new Setup(false,5);final Block replacement=new Block();
  ForgeHooks.hook=new Runnable(){public void run(){foreign.world.blocks.put(TwoBlockPlayerPlacementTest.PairWorld.key(16,70,0),replacement);foreign.world.tiles.remove(TwoBlockPlayerPlacementTest.PairWorld.key(16,70,0));}};
  check(!foreign.remove(false,true) && foreign.world.getBlock(16,70,0)==replacement && foreign.base.drops==0);
  Setup partial=new Setup(false,5);partial.world.afterWrite=new Runnable(){public void run(){Protection.x=15;Protection.y=70;Protection.z=0;}};
  check(!partial.remove(true,true) && partial.world.getBlock(16,70,0)==Blocks.air && partial.world.getBlock(15,70,0)==partial.base && partial.base.drops==0);
  Setup nested=new Setup(false,5);final boolean[] again={true};
  ForgeHooks.hook=new Runnable(){public void run(){again[0]=nested.remove(false,true);}};
  check(nested.remove(true,true) && !again[0] && nested.base.drops==1);
  Setup direct=new Setup(false,5);TwoBlockMachineLayout.Position end=direct.end();
  check(direct.dummy.removedByPlayer(direct.world,direct.player,end.x,end.y,end.z,true) && direct.base.drops==1);
 }
}
