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
  Setup a=new Setup();check(a.checkPlace() && a.w.checks==2 && Protection.calls==4 && a.s.stackSize==1);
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
  Setup slot=new Setup();Protection.hook=new Runnable(){public void run(){slot.p.inventory.currentItem++;}};check(!slot.checkPlace());
  Setup changedTag=new Setup();Protection.hook=new Runnable(){public void run(){changedTag.s.tag++;}};check(!changedTag.checkPlace());
  Setup changedBlock=new Setup();Protection.hook=new Runnable(){public void run(){changedBlock.w.blocks.put(World.key(16,70,0),new Block());}};check(!changedBlock.checkPlace());
  Setup changedCollision=new Setup();changedCollision.w.collisionHook=new Runnable(){public void run(){changedCollision.p.held=new ItemStack();}};check(!changedCollision.checkPlace());
  Setup thrower=new Setup();Protection.fail=true;check(!thrower.checkPlace());
  Setup nested=new Setup();final boolean[] inner={true};Protection.hook=new Runnable(){public void run(){inner[0]=nested.checkPlace();}};
  check(nested.checkPlace() && !inner[0]);Protection.hook=null;
  check(!TwoBlockPlacementPreflight.canPlace(nested.w,nested.p,nested.s,nested.layout,-1));
  check(!TwoBlockPlacementPreflight.canPlace(nested.w,nested.p,nested.s,null,1));
  for(int direction=0;direction<6;direction++){
   Setup v=new Setup();v.layout=TwoBlockMachineLayout.tesla(15,70,0,direction,256);check(v.checkPlace());
  }
  for(int direction=2;direction<6;direction++){
   Setup v=new Setup();v.layout=TwoBlockMachineLayout.turret(15,70,0,direction,256);check(v.checkPlace());
  }
 }
}
