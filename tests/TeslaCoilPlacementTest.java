package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

/** ItemBlock and paired placement against a fake Forge world. */
public final class TeslaCoilPlacementTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static class Setup extends TwoBlockPlayerPlacementTest.Setup {
  final ItemBlockTeslaCoil item;
  Setup(int direction){super(false,direction);IEContent.blockTeslaCoilPrototype=base;IEContent.blockTwoBlockMachineDummy=dummy;
   w.captureBlockSnapshots=true;s.stackSize=2;item=new ItemBlockTeslaCoil(base);}
  boolean use(int dir){return item.onItemUse(s,p,w,15,70,0,dir,.5f,.5f,.5f);}
 }
 public static void main(String[] args){
  for(int dir=0;dir<6;dir++){
   Setup s=new Setup(dir);final boolean[] captureDuringEvent={true};
   ForgeEventFactory.hook=new Runnable(){public void run(){captureDuringEvent[0]=s.w.captureBlockSnapshots;}};
   check(s.use(dir));TwoBlockMachineLayout.Position d=s.layout.dummy();
   check(s.w.getBlock(15,70,0)==s.base && s.w.getBlock(d.x,d.y,d.z)==s.dummy && s.s.stackSize==1);
   check(((FakeMaster)s.w.getTileEntity(15,70,0)).hasOwner() && ForgeEventFactory.calls==1 && s.w.notifications==2);
   check(!captureDuringEvent[0] && s.w.captureBlockSnapshots && s.w.capturedBlockSnapshots.isEmpty());
   check(TwoBlockMachineResolver.partner(s.w,s.base,s.dummy,s.w.getTileEntity(15,70,0))==s.w.getTileEntity(d.x,d.y,d.z));
  }
  // Full fake-world lifecycle: player placement, owner, linked auxiliary and one drop.
  Setup lifecycle=new Setup(5);check(lifecycle.use(5));net.minecraft.entity.player.EntityPlayerMP breaker=new net.minecraft.entity.player.EntityPlayerMP();
  breaker.worldObj=lifecycle.w;breaker.held=lifecycle.s;TwoBlockMachineLayout.Position linked=lifecycle.layout.dummy();
  net.minecraftforge.common.ForgeHooks.cancel=false;net.minecraftforge.common.ForgeHooks.hook=null;
  check(lifecycle.dummy.removedByPlayer(lifecycle.w,breaker,linked.x,linked.y,linked.z,true));
  check(lifecycle.air() && lifecycle.base.drops==1 && lifecycle.s.stackSize==1);
  Setup recursion=new Setup(1);final boolean[] nested={true};
  ForgeEventFactory.hook=new Runnable(){public void run(){nested[0]=TwoBlockTeslaItemPlacement.place(recursion.w,recursion.p,recursion.s,recursion.base,15,70,0,1);}};
  check(recursion.use(1) && !nested[0] && recursion.s.stackSize==1 && !recursion.air());
  Setup creative=new Setup(1);creative.p.capabilities.isCreativeMode=true;int before=creative.s.stackSize;
  check(creative.use(1));creative.s.stackSize=before; // the vanilla creative interaction manager restores the count
  check(creative.s.stackSize==2 && ((FakeMaster)creative.w.getTileEntity(15,70,0)).hasOwner());
  Setup cancel=new Setup(1);ForgeEventFactory.cancel=true;check(cancel.use(1) && cancel.air() && cancel.s.stackSize==2 && cancel.w.captureBlockSnapshots);
  Setup denied=new Setup(1);Protection.x=15;Protection.y=71;Protection.z=0;
  check(denied.use(1) && denied.air() && denied.s.stackSize==2 && ForgeEventFactory.calls==0);
  Setup fail=new Setup(5);fail.w.failDummy=true;
  check(fail.use(5) && fail.s.stackSize==1 && !fail.air() && fail.w.captureBlockSnapshots);
  Setup mutation=new Setup(5);ForgeEventFactory.hook=new Runnable(){public void run(){mutation.s.tag++;}};
  check(mutation.use(5) && mutation.s.stackSize==1 && !mutation.air() && mutation.w.captureBlockSnapshots);
  Setup nestedSnapshots=new Setup(1);nestedSnapshots.w.capturedBlockSnapshots.add(BlockSnapshot.getBlockSnapshot(nestedSnapshots.w,9,9,9));
  check(nestedSnapshots.use(1) && nestedSnapshots.air() && nestedSnapshots.s.stackSize==2 && nestedSnapshots.w.capturedBlockSnapshots.size()==1);
  Setup missingContext=new Setup(1);missingContext.w.captureBlockSnapshots=false;
  check(missingContext.use(1) && missingContext.air() && missingContext.s.stackSize==2 && !missingContext.w.captureBlockSnapshots);
  Setup noProfile=new Setup(1);noProfile.p.profile.id=null;check(noProfile.use(1) && noProfile.air() && noProfile.s.stackSize==2);
  Setup noSpace=new Setup(1);noSpace.w.blocks.put(TwoBlockPlayerPlacementTest.PairWorld.key(15,71,0),new net.minecraft.block.Block());
  check(noSpace.use(1) && noSpace.w.getBlock(15,70,0)==Blocks.air && noSpace.s.stackSize==2);
  Setup entity=new Setup(1);entity.w.collision=false;check(entity.use(1) && entity.air() && entity.s.stackSize==2);
  Setup notice=new Setup(1);notice.w.onNotify=new Runnable(){public void run(){notice.p.inventory.currentItem=1;}};
  check(notice.use(1) && notice.s.stackSize==1 && !notice.air() && notice.w.captureBlockSnapshots);
  Setup client=new Setup(1);client.w.isRemote=true;client.w.captureBlockSnapshots=false;
  check(client.item.placeBlockAt(client.s,client.p,client.w,15,70,0,1,0,0,0,0) && client.air());
  Setup height=new Setup(1);check(!height.item.placeBlockAt(height.s,height.p,height.w,0,255,0,1,0,0,0,0));
 }
}
