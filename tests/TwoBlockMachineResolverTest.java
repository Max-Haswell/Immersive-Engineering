import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class TwoBlockMachineResolverTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static final UUID ID=new UUID(2,3);
 static class Part extends TileEntity implements TwoBlockMachineResolver.Part {
  TwoBlockMachineLink link;Runnable hook;int calls;
  Part(TwoBlockMachineLink l){link=l;}
  public TwoBlockMachineLink getTwoBlockMachineLink(){calls++;if(hook!=null)hook.run();return link;}
 }
 static class Setup {
  World w=new World();Block block=new Block();Part base,dummy;
  Setup(boolean turret,int direction){
   base=new Part(TwoBlockMachineLink.create(ID,turret,false,direction,15,70,0,256));
   dummy=new Part(TwoBlockMachineLink.create(ID,turret,true,direction,15,70,0,256));
   TwoBlockMachineLayout.Position d=dummy.link.position();w.put(15,70,0,block,base);w.put(d.x,d.y,d.z,block,dummy);
  }
  TileEntity get(TileEntity t){return TwoBlockMachineResolver.partner(w,block,t);}
 }
 public static void main(String[] args){
  for(int kind=0;kind<2;kind++)for(int dir=kind==0?0:2;dir<6;dir++){
   Setup s=new Setup(kind==1,dir);check(s.get(s.base)==s.dummy && s.get(s.dummy)==s.base && s.w.unloadedReads==0);
  }
  Setup distinct=new Setup(false,5);Block auxiliary=new Block();distinct.w.blocks.put(World.key(16,70,0),auxiliary);
  check(TwoBlockMachineResolver.partner(distinct.w,distinct.block,auxiliary,distinct.base)==distinct.dummy);
  check(TwoBlockMachineResolver.partner(distinct.w,auxiliary,distinct.block,distinct.dummy)==distinct.base);
  check(TwoBlockMachineResolver.partner(distinct.w,distinct.block,distinct.base)==null);
  check(TwoBlockMachineResolver.partner(distinct.w,auxiliary,distinct.block,distinct.base)==null);
  check(TwoBlockMachineResolver.partner(distinct.w,distinct.block,null,distinct.base)==null);
  Setup unloaded=new Setup(false,5);unloaded.w.unloaded.add(World.key(16,70,0));check(unloaded.get(unloaded.base)==null && unloaded.w.unloadedReads==0);
  Setup sourceUnloaded=new Setup(false,5);sourceUnloaded.w.unloaded.add(World.key(15,70,0));check(sourceUnloaded.get(sourceUnloaded.base)==null && sourceUnloaded.w.unloadedReads==0);
  Setup legacy=new Setup(false,5);legacy.dummy.link=null;check(legacy.get(legacy.base)==null);
  Setup foreign=new Setup(false,5);foreign.dummy.link=TwoBlockMachineLink.create(new UUID(4,5),false,true,5,15,70,0,256);check(foreign.get(foreign.base)==null);
  Setup wrongRole=new Setup(false,5);wrongRole.dummy.link=wrongRole.base.link;check(wrongRole.get(wrongRole.base)==null);
  Setup wrongKind=new Setup(false,5);wrongKind.dummy.link=TwoBlockMachineLink.create(ID,true,true,5,15,70,0,256);check(wrongKind.get(wrongKind.base)==null);
  Setup height=new Setup(false,5);height.w.height=70;check(height.get(height.base)==null && height.w.unloadedReads==0);
  Setup missing=new Setup(false,5);missing.w.tiles.remove(World.key(16,70,0));check(missing.get(missing.base)==null);
  Setup wrongBlock=new Setup(false,5);wrongBlock.w.blocks.put(World.key(16,70,0),new Block());check(wrongBlock.get(wrongBlock.base)==null);
  Setup invalid=new Setup(false,5);invalid.dummy.invalid=true;check(invalid.get(invalid.base)==null);
  Setup otherWorld=new Setup(false,5);otherWorld.dummy.setWorldObj(new World());check(otherWorld.get(otherWorld.base)==null);
  Setup moved=new Setup(false,5);moved.dummy.xCoord=99;check(moved.get(moved.base)==null);
  Setup replaced=new Setup(false,5);replaced.dummy.hook=new Runnable(){public void run(){replaced.w.tiles.put(World.key(15,70,0),new TileEntity());}};check(replaced.get(replaced.base)==null);
  Setup unloadDuring=new Setup(false,5);unloadDuring.base.hook=new Runnable(){public void run(){unloadDuring.w.unloaded.add(World.key(16,70,0));}};check(unloadDuring.get(unloadDuring.base)==null && unloadDuring.w.unloadedReads==0);
  Setup invalidDuring=new Setup(false,5);invalidDuring.dummy.hook=new Runnable(){public void run(){invalidDuring.base.invalid=true;}};check(invalidDuring.get(invalidDuring.base)==null);
  Setup changedLink=new Setup(false,5);changedLink.dummy.hook=new Runnable(){public void run(){if(changedLink.dummy.calls==2)changedLink.dummy.link=null;}};check(changedLink.get(changedLink.base)==null);
  Setup fail=new Setup(false,5);fail.base.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(fail.get(fail.base)==null);fail.base.hook=null;check(fail.get(fail.base)==fail.dummy);
  Setup reentry=new Setup(false,5);final boolean[] nested={true};reentry.base.hook=new Runnable(){public void run(){nested[0]=reentry.get(reentry.base)!=null;}};
  check(reentry.get(reentry.base)==reentry.dummy && !nested[0]);
  check(TwoBlockMachineResolver.partner(null,reentry.block,reentry.base)==null);
 }
}
