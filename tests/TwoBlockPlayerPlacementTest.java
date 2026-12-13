package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.*;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public final class TwoBlockPlayerPlacementTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class PairWorld extends World {
  final Map<String,Block> blocks=new HashMap<String,Block>();final Map<String,TileEntity> tiles=new HashMap<String,TileEntity>();
  boolean failDummy;Runnable afterWrite;
  static String key(int x,int y,int z){return x+","+y+","+z;}
  @Override public Block getBlock(int x,int y,int z){Block b=blocks.get(key(x,y,z));return b==null?Blocks.air:b;}
  @Override public int getBlockMetadata(int x,int y,int z){return 0;}
  @Override public TileEntity getTileEntity(int x,int y,int z){return tiles.get(key(x,y,z));}
  @Override public boolean setBlock(int x,int y,int z,Block block,int meta,int flags){
   String k=key(x,y,z);setCalls++;
   if(block==Blocks.air){blocks.remove(k);tiles.remove(k);if(afterWrite!=null)afterWrite.run();return true;}
   TileEntity t=block instanceof BlockTeslaCoil?((BlockTeslaCoil)block).createNewTileEntity(this,meta):block instanceof BlockGunTurretPrototype?((BlockGunTurretPrototype)block).createNewTileEntity(this,meta):((BlockTwoBlockMachineDummy)block).createNewTileEntity(this,meta);
   t.setWorldObj(this);t.xCoord=x;t.yCoord=y;t.zCoord=z;blocks.put(k,block);tiles.put(k,t);
   if(afterWrite!=null)afterWrite.run();return !(block instanceof BlockTwoBlockMachineDummy && failDummy);
  }
 }
 static class Setup {
  final PairWorld w=new PairWorld();final EntityPlayer p=new EntityPlayer();final ItemStack s=new ItemStack();
  final Block base;final BlockTwoBlockMachineDummy dummy=new BlockTwoBlockMachineDummy();final TwoBlockMachineLayout layout;
  Setup(boolean turret,int direction){Protection.x=Protection.y=Protection.z=999;Protection.calls=0;Protection.hook=null;Protection.fail=false;
   FakeMaster.ownerHook=null;ForgeEventFactory.cancel=ForgeEventFactory.fail=false;ForgeEventFactory.calls=0;ForgeEventFactory.hook=null;
   base=turret?new BlockGunTurretPrototype():new BlockTeslaCoil();layout=turret?TwoBlockMachineLayout.turret(15,70,0,direction,256):TwoBlockMachineLayout.tesla(15,70,0,direction,256);
   p.worldObj=w;p.held=s;s.item=Item.getItemFromBlock(base);
  }
  TwoBlockPlayerPlacement.Attempt run(){return TwoBlockPlayerPlacement.begin(w,p,s,layout,base,dummy,1);}
  boolean air(){TwoBlockMachineLayout.Position d=layout.dummy();return w.getBlock(15,70,0)==Blocks.air && w.getBlock(d.x,d.y,d.z)==Blocks.air;}
 }
 public static void main(String[] args){
  for(int type=0;type<2;type++)for(int dir=type==1?2:0;dir<6;dir++){
   Setup v=new Setup(type==1,dir);TwoBlockPlayerPlacement.Attempt a=v.run();check(a.result==TwoBlockPlayerPlacement.Result.READY && v.w.setCalls==2 && v.s.stackSize==1);
   check(!((FakeMaster)v.w.getTileEntity(15,70,0)).hasOwner());
   check(a.abort()==TwoBlockPlayerPlacement.AbortResult.ABORTED && v.air() && v.s.stackSize==1);
   check(a.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN);
  }
  // Explicit Forge multi-place event and one-shot ownership transition for both machine kinds.
  for(int kind=0;kind<2;kind++)for(int dir=kind==1?2:0;dir<6;dir++){
   Setup v=new Setup(kind==1,dir);
   TwoBlockForgePlacementEvent event=TwoBlockForgePlacementEvent.capture(v.w,v.p,v.layout,1);check(event!=null);
   TwoBlockPlayerPlacement.Attempt a=TwoBlockPlayerPlacement.begin(v.w,v.p,v.s,v.layout,v.base,v.dummy,1,event);
   check(a.result==TwoBlockPlayerPlacement.Result.READY && ForgeEventFactory.calls==1 && ForgeEventFactory.last.size()==2);
   check(ForgeEventFactory.last.get(0).replacedBlock==Blocks.air && ForgeEventFactory.last.get(1).replacedBlock==Blocks.air);
   check(ForgeEventFactory.last.get(0).x==15 && ForgeEventFactory.last.get(0).y==70 && ForgeEventFactory.last.get(0).z==0);
   check(ForgeEventFactory.last.get(1).x==v.layout.dummy().x && ForgeEventFactory.last.get(1).y==v.layout.dummy().y && ForgeEventFactory.last.get(1).z==v.layout.dummy().z);
   check(!event.allowed() && a.commitOwner()==TwoBlockPlayerPlacement.CommitResult.OWNED);
   check(((FakeMaster)v.w.getTileEntity(15,70,0)).hasOwner() && v.s.stackSize==1);
   check(a.commitOwner()==TwoBlockPlayerPlacement.CommitResult.UNCERTAIN && a.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN);
  }
  Setup cancelEvent=new Setup(false,5);TwoBlockForgePlacementEvent cancelHook=TwoBlockForgePlacementEvent.capture(cancelEvent.w,cancelEvent.p,cancelEvent.layout,1);
  ForgeEventFactory.cancel=true;check(TwoBlockPlayerPlacement.begin(cancelEvent.w,cancelEvent.p,cancelEvent.s,cancelEvent.layout,cancelEvent.base,cancelEvent.dummy,1,cancelHook).result==TwoBlockPlayerPlacement.Result.REJECTED && cancelEvent.air());
  Setup exceptionEvent=new Setup(false,5);TwoBlockForgePlacementEvent failingHook=TwoBlockForgePlacementEvent.capture(exceptionEvent.w,exceptionEvent.p,exceptionEvent.layout,1);
  ForgeEventFactory.fail=true;check(TwoBlockPlayerPlacement.begin(exceptionEvent.w,exceptionEvent.p,exceptionEvent.s,exceptionEvent.layout,exceptionEvent.base,exceptionEvent.dummy,1,failingHook).result==TwoBlockPlayerPlacement.Result.REJECTED && exceptionEvent.air());
  Setup eventMutation=new Setup(false,5);TwoBlockForgePlacementEvent changedHook=TwoBlockForgePlacementEvent.capture(eventMutation.w,eventMutation.p,eventMutation.layout,1);
  ForgeEventFactory.hook=new Runnable(){public void run(){eventMutation.s.tag++;}};
  check(TwoBlockPlayerPlacement.begin(eventMutation.w,eventMutation.p,eventMutation.s,eventMutation.layout,eventMutation.base,eventMutation.dummy,1,changedHook).result==TwoBlockPlayerPlacement.Result.UNCERTAIN && !eventMutation.air());
  Setup noOwner=new Setup(false,5);TwoBlockPlayerPlacement.Attempt open=noOwner.run();check(open.result==TwoBlockPlayerPlacement.Result.READY);
  Protection.x=15;Protection.y=70;Protection.z=0;check(open.commitOwner()==TwoBlockPlayerPlacement.CommitResult.UNCERTAIN && !noOwner.air());
  Setup ownerSideEffect=new Setup(false,5);TwoBlockPlayerPlacement.Attempt ownedAttempt=ownerSideEffect.run();
  FakeMaster.ownerHook=new Runnable(){public void run(){Protection.x=15;Protection.y=70;Protection.z=0;}};
  check(ownedAttempt.commitOwner()==TwoBlockPlayerPlacement.CommitResult.UNCERTAIN && ((FakeMaster)ownerSideEffect.w.getTileEntity(15,70,0)).hasOwner());
  Setup ownerThrow=new Setup(false,5);TwoBlockPlayerPlacement.Attempt thrown=ownerThrow.run();
  FakeMaster.ownerHook=new Runnable(){public void run(){throw new IllegalStateException();}};
  check(thrown.commitOwner()==TwoBlockPlayerPlacement.CommitResult.UNCERTAIN && ((FakeMaster)ownerThrow.w.getTileEntity(15,70,0)).hasOwner());FakeMaster.ownerHook=null;
  Setup wrongItem=new Setup(false,5);wrongItem.s.item=new Item();check(wrongItem.run().result==TwoBlockPlayerPlacement.Result.REJECTED && wrongItem.w.setCalls==0);
  Setup wrongLayout=new Setup(true,2);TwoBlockMachineLayout sideways=TwoBlockMachineLayout.tesla(15,70,0,2,256);
  check(TwoBlockPlayerPlacement.begin(wrongLayout.w,wrongLayout.p,wrongLayout.s,sideways,wrongLayout.base,wrongLayout.dummy,1).result==TwoBlockPlayerPlacement.Result.REJECTED && wrongLayout.w.setCalls==0);
  Setup creative=new Setup(false,5);creative.p.capabilities.isCreativeMode=true;TwoBlockPlayerPlacement.Attempt creativeAttempt=creative.run();
  check(creativeAttempt.result==TwoBlockPlayerPlacement.Result.READY && creativeAttempt.abort()==TwoBlockPlayerPlacement.AbortResult.ABORTED && creative.s.stackSize==1);
  Setup denied=new Setup(false,5);Protection.x=16;Protection.y=70;Protection.z=0;
  check(denied.run().result==TwoBlockPlayerPlacement.Result.REJECTED && denied.w.setCalls==0);
  Setup far=new Setup(false,5);far.p.distance=Double.NaN;check(far.run().result==TwoBlockPlayerPlacement.Result.REJECTED);
  Setup dead=new Setup(false,5);dead.p.isDead=true;check(dead.run().result==TwoBlockPlayerPlacement.Result.REJECTED);
  Setup mutation=new Setup(false,5);Protection.hook=new Runnable(){public void run(){if(Protection.calls==5)mutation.s.tag++;}};
  check(mutation.run().result==TwoBlockPlayerPlacement.Result.REJECTED && mutation.w.setCalls==0);
  Setup afterBase=new Setup(false,5);Protection.hook=new Runnable(){public void run(){if(Protection.calls==9)afterBase.p.inventory.currentItem++;}};
  check(afterBase.run().result==TwoBlockPlayerPlacement.Result.UNCERTAIN && afterBase.w.getBlock(15,70,0)==afterBase.base);
  Setup rightsRevoked=new Setup(false,5);Protection.hook=new Runnable(){public void run(){if(Protection.calls==9){Protection.x=15;Protection.y=70;Protection.z=0;}}};
  check(rightsRevoked.run().result==TwoBlockPlayerPlacement.Result.UNCERTAIN && rightsRevoked.w.getBlock(15,70,0)==rightsRevoked.base);
  Setup callbackError=new Setup(false,5);Protection.hook=new Runnable(){public void run(){if(Protection.calls==9)throw new IllegalStateException();}};
  check(callbackError.run().result==TwoBlockPlayerPlacement.Result.REJECTED && callbackError.air());
  Setup collisionAfterWrite=new Setup(false,5);collisionAfterWrite.w.onCollision=new Runnable(){public void run(){if(collisionAfterWrite.w.setCalls>0)collisionAfterWrite.w.collision=false;}};
  check(collisionAfterWrite.run().result==TwoBlockPlayerPlacement.Result.UNCERTAIN && collisionAfterWrite.w.getBlock(15,70,0)==collisionAfterWrite.base);
  Setup failed=new Setup(false,5);failed.w.failDummy=true;check(failed.run().result==TwoBlockPlayerPlacement.Result.UNCERTAIN);
  check(failed.w.getBlock(15,70,0)==Blocks.air && failed.w.getBlock(16,70,0)==failed.dummy);
  Setup revoke=new Setup(false,5);TwoBlockPlayerPlacement.Attempt reserved=revoke.run();check(reserved.result==TwoBlockPlayerPlacement.Result.READY);
  Protection.x=15;Protection.y=70;Protection.z=0;check(reserved.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN && !revoke.air());
  Setup partial=new Setup(false,5);TwoBlockPlayerPlacement.Attempt partialAttempt=partial.run();check(partialAttempt.result==TwoBlockPlayerPlacement.Result.READY);
  partial.w.afterWrite=new Runnable(){public void run(){if(partial.w.getBlock(16,70,0)==Blocks.air){Protection.x=15;Protection.y=70;Protection.z=0;}}};
  check(partialAttempt.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN && partial.w.getBlock(15,70,0)==partial.base && partial.w.getBlock(16,70,0)==Blocks.air);
  Setup entityEnters=new Setup(false,5);TwoBlockPlayerPlacement.Attempt guarded=entityEnters.run();check(guarded.result==TwoBlockPlayerPlacement.Result.READY);
  entityEnters.w.collision=false;check(guarded.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN && !entityEnters.air());
  Setup contentChanged=new Setup(false,5);TwoBlockPlayerPlacement.Attempt content=contentChanged.run();check(content.result==TwoBlockPlayerPlacement.Result.READY);
  ((FakeMaster)contentChanged.w.getTileEntity(15,70,0)).stored=5;check(content.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN && !contentChanged.air());
  Setup replaced=new Setup(false,5);TwoBlockPlayerPlacement.Attempt orphan=replaced.run();check(orphan.result==TwoBlockPlayerPlacement.Result.READY);
  Block foreign=new Block();replaced.w.blocks.put(PairWorld.key(16,70,0),foreign);replaced.w.tiles.remove(PairWorld.key(16,70,0));
  check(orphan.abort()==TwoBlockPlayerPlacement.AbortResult.UNCERTAIN && replaced.w.getBlock(16,70,0)==foreign);
 }
}
