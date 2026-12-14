package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.event.ForgeEventFactory;

/** Real player bridge and item accounting, executed in a fake Forge world. */
public final class GunTurretPlacementTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Setup extends TwoBlockPlayerPlacementTest.Setup {
  final ItemBlockGunTurretPrototype item;
  Setup(float yaw){super(true,2);p.rotationYaw=yaw;IEContent.blockGunTurretPrototype=base;IEContent.blockTwoBlockMachineDummy=dummy;
   w.captureBlockSnapshots=true;s.stackSize=2;item=new ItemBlockGunTurretPrototype(base);}
  boolean use(){return item.onItemUse(s,p,w,15,70,0,1,.5f,.5f,.5f);}
  boolean baseAir(){return w.getBlock(15,70,0)==Blocks.air;}
 }
 public static void main(String[] args){
  float[] yaw={0,90,180,270};int[] dirs={3,4,2,5};
  for(int i=0;i<4;i++){
   Setup s=new Setup(yaw[i]);check(s.use());
   check(s.w.getBlock(15,70,0)==s.base && s.w.getBlock(15,71,0)==s.dummy && s.s.stackSize==1);
   FakeMaster master=(FakeMaster)s.w.getTileEntity(15,70,0);check(master.hasOwner() && master.getTwoBlockMachineLink().facing()==dirs[i]);
   check(TwoBlockMachineResolver.partner(s.w,s.base,s.dummy,master)==s.w.getTileEntity(15,71,0));
   check(ForgeEventFactory.calls==1 && s.w.notifications==2 && s.w.captureBlockSnapshots && s.w.capturedBlockSnapshots.isEmpty());
   net.minecraft.entity.player.EntityPlayerMP breaker=new net.minecraft.entity.player.EntityPlayerMP();breaker.worldObj=s.w;breaker.held=s.s;
   net.minecraftforge.common.ForgeHooks.cancel=false;net.minecraftforge.common.ForgeHooks.hook=null;
   check(s.dummy.removedByPlayer(s.w,breaker,15,71,0,true));
   check(s.baseAir() && s.w.getBlock(15,71,0)==Blocks.air && s.base.drops==1);
  }
  Setup cancel=new Setup(180);ForgeEventFactory.cancel=true;check(cancel.use() && cancel.baseAir() && cancel.s.stackSize==2);
  Setup deny=new Setup(180);Protection.x=15;Protection.y=71;Protection.z=0;check(deny.use() && deny.baseAir() && deny.s.stackSize==2);
  Setup blocked=new Setup(180);blocked.w.blocks.put(TwoBlockPlayerPlacementTest.PairWorld.key(15,70,-1),new Block());
  check(blocked.use() && blocked.baseAir() && blocked.s.stackSize==2 && ForgeEventFactory.calls==0);
  Setup eventBlock=new Setup(180);ForgeEventFactory.hook=new Runnable(){public void run(){eventBlock.w.blocks.put(TwoBlockPlayerPlacementTest.PairWorld.key(15,70,-1),new Block());}};
  check(eventBlock.use() && eventBlock.baseAir() && eventBlock.w.getBlock(15,71,0)==Blocks.air && eventBlock.s.stackSize==2);
  Setup callback=new Setup(180);ForgeEventFactory.hook=new Runnable(){public void run(){callback.s.tag++;}};
  check(callback.use() && !callback.baseAir() && callback.s.stackSize==1 && callback.w.captureBlockSnapshots);
  Setup recursion=new Setup(180);final boolean[] nested={true};
  ForgeEventFactory.hook=new Runnable(){public void run(){nested[0]=TwoBlockTurretItemPlacement.place(recursion.w,recursion.p,recursion.s,recursion.base,15,70,0,1);}};
  check(recursion.use() && !nested[0] && recursion.s.stackSize==1);
  Setup upper=new Setup(180);upper.w.blocks.put(TwoBlockPlayerPlacementTest.PairWorld.key(15,71,0),new Block());
  check(upper.use() && upper.baseAir() && upper.s.stackSize==2);
  Setup client=new Setup(0);client.w.isRemote=true;check(client.item.placeBlockAt(client.s,client.p,client.w,15,70,0,1,0,0,0,0) && client.baseAir());
  Setup noSnapshots=new Setup(180);noSnapshots.w.captureBlockSnapshots=false;check(noSnapshots.use() && noSnapshots.baseAir() && noSnapshots.s.stackSize==2);
  Setup noProfile=new Setup(180);noProfile.p.profile.id=null;check(noProfile.use() && noProfile.baseAir() && noProfile.s.stackSize==2);
  Setup badYaw=new Setup(Float.NaN);check(!badYaw.item.placeBlockAt(badYaw.s,badYaw.p,badYaw.w,15,70,0,1,0,0,0,0));
 }
}
