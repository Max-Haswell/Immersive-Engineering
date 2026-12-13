import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLayout;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockPlacementPreflight;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class TwoBlockPlacementPreflightTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Setup {
  final World w=new World();final EntityPlayer p=new EntityPlayer();final ItemStack s=new ItemStack();
  TwoBlockMachineLayout layout=TwoBlockMachineLayout.tesla(15,70,0,5,256);
  Setup(){p.worldObj=w;p.held=s;Protection.x=Protection.y=Protection.z=999;Protection.calls=0;Protection.hook=null;Protection.fail=false;}
  boolean checkPlace(){return TwoBlockPlacementPreflight.canPlace(w,p,s,layout,1);}
 }
 public static void main(String[] args){
  Setup a=new Setup();check(a.checkPlace() && a.w.checks==3 && Protection.calls==4 && a.s.stackSize==1);
  Setup blocked=new Setup();Protection.x=16;Protection.y=70;Protection.z=0;check(!blocked.checkPlace());
  Setup blockedBase=new Setup();Protection.x=15;Protection.y=70;Protection.z=0;check(!blockedBase.checkPlace());
  Setup unloaded=new Setup();unloaded.w.unloaded.add(World.key(16,70,0));check(!unloaded.checkPlace());
  Setup replaced=new Setup();replaced.w.blocks.put(World.key(16,70,0),new Block());check(!replaced.checkPlace());
  Setup tile=new Setup();tile.w.tiles.put(World.key(15,70,0),new TileEntity());check(!tile.checkPlace());
  Setup badMeta=new Setup();badMeta.w.metadata.put(World.key(15,70,0),1);check(!badMeta.checkPlace());
  Setup collision=new Setup();collision.w.collision=false;check(!collision.checkPlace());
  Setup height=new Setup();height.w.height=70;check(!height.checkPlace());
  Setup far=new Setup();far.p.distance=Double.NaN;check(!far.checkPlace());far.p.distance=65;check(!far.checkPlace());
  Setup remote=new Setup();remote.w.isRemote=true;check(!remote.checkPlace());
  Setup noEdit=new Setup();noEdit.p.edit=false;check(!noEdit.checkPlace());
  Setup dead=new Setup();dead.p.isDead=true;check(!dead.checkPlace());
  Setup changedMode=new Setup();Protection.hook=new Runnable(){public void run(){changedMode.p.capabilities.isCreativeMode=true;}};check(!changedMode.checkPlace());
  Setup killed=new Setup();Protection.hook=new Runnable(){public void run(){killed.p.isDead=true;}};check(!killed.checkPlace());
  Setup slot=new Setup();Protection.hook=new Runnable(){public void run(){slot.p.inventory.currentItem++;}};check(!slot.checkPlace());
  Setup changedTag=new Setup();Protection.hook=new Runnable(){public void run(){changedTag.s.tag++;}};check(!changedTag.checkPlace());
  Setup changedBlock=new Setup();Protection.hook=new Runnable(){public void run(){changedBlock.w.blocks.put(World.key(16,70,0),new Block());}};check(!changedBlock.checkPlace());
  Setup changedCollision=new Setup();changedCollision.w.collisionHook=new Runnable(){public void run(){changedCollision.p.held=new ItemStack();}};check(!changedCollision.checkPlace());
  // The second part's permission callback can create a collision in either cell.
  for(int part=0;part<2;part++){
   final Setup spawned=new Setup();final int target=part;
   Protection.hook=new Runnable(){public void run(){if(Protection.calls==4){spawned.w.entityX=15.5+target;spawned.w.entityY=70.5;spawned.w.entityZ=.5;}}};
   check(!spawned.checkPlace() && spawned.w.checks==3);
  }
  Setup finalCallback=new Setup();finalCallback.w.collisionHook=new Runnable(){public void run(){if(finalCallback.w.checks==3)finalCallback.s.tag++;}};
  check(!finalCallback.checkPlace());
  Setup finalThrow=new Setup();finalThrow.w.collisionHook=new Runnable(){public void run(){if(finalThrow.w.checks==3)throw new IllegalStateException();}};
  check(!finalThrow.checkPlace());finalThrow.w.collisionHook=null;check(finalThrow.checkPlace());
  Setup thrower=new Setup();Protection.fail=true;check(!thrower.checkPlace());
  Setup nested=new Setup();final boolean[] inner={true};Protection.hook=new Runnable(){public void run(){inner[0]=nested.checkPlace();}};
  check(nested.checkPlace() && !inner[0]);Protection.hook=null;
  check(!TwoBlockPlacementPreflight.canPlace(nested.w,nested.p,nested.s,nested.layout,-1));
  check(!TwoBlockPlacementPreflight.canPlace(nested.w,nested.p,nested.s,null,1));
  for(int direction=0;direction<6;direction++){
   Setup v=new Setup();v.layout=TwoBlockMachineLayout.tesla(15,70,0,direction,256);check(v.checkPlace());
   TwoBlockMachineLayout.Position b=v.layout.base(),d=v.layout.dummy();
   check(v.w.lastArea.x==Math.min(b.x,d.x) && v.w.lastArea.maxX==(double)Math.max(b.x,d.x)+1);
   check(v.w.lastArea.y==Math.min(b.y,d.y) && v.w.lastArea.maxY==(double)Math.max(b.y,d.y)+1);
   check(v.w.lastArea.z==Math.min(b.z,d.z) && v.w.lastArea.maxZ==(double)Math.max(b.z,d.z)+1);
  }
  for(int direction=2;direction<6;direction++){
   Setup v=new Setup();v.layout=TwoBlockMachineLayout.turret(15,70,0,direction,256);check(v.checkPlace());
  }
 }
}
