import blusunrize.immersiveengineering.common.entities.ChemthrowerImpactGuard;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
public class ChemthrowerImpactGuardTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  final World w=new World();final MovingObjectPosition hit=new MovingObjectPosition();hit.typeOfHit=MovingObjectPosition.MovingObjectType.BLOCK;hit.blockX=10;hit.blockY=50;hit.blockZ=10;
  Protection.Owner owner=new Protection.Owner();
  for(int i=0;i<6;i++){
   hit.sideHit=i;ForgeDirection d=ForgeDirection.getOrientation(i);check(ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
   owner.blockedX=10+d.offsetX;owner.blockedY=50+d.offsetY;owner.blockedZ=10+d.offsetZ;
   check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));owner.blockedX=owner.blockedY=owner.blockedZ=1000;
  }
  owner.blockedX=10;owner.blockedY=50;owner.blockedZ=10;check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));owner.blockedX=1000;
  hit.sideHit=6;check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));hit.sideHit=1;hit.blockY=255;check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
  hit.blockY=50;hit.blockX=Integer.MAX_VALUE;hit.sideHit=5;check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
  hit.blockX=10;hit.sideHit=0;w.isRemote=true;check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));w.isRemote=false;
  owner.calls=0;owner.callback=new Runnable(){public void run(){w.loaded=false;}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner) && owner.calls==1);w.loaded=true;
  owner.calls=0;owner.callback=new Runnable(){public void run(){hit.sideHit=1;}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner) && owner.calls==1);hit.sideHit=0;
  owner.callback=new Runnable(){public void run(){hit.blockX=11;}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));hit.blockX=10;
  owner.callback=new Runnable(){public void run(){w.block=new net.minecraft.block.Block();}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
  owner.callback=new Runnable(){public void run(){w.meta++;}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
  owner.callback=new Runnable(){public void run(){w.tile=new net.minecraft.tileentity.TileEntity();}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
  owner.callback=new Runnable(){public void run(){w.isRemote=true;}};
  check(!ChemthrowerImpactGuard.canExtinguish(w,hit,owner));
 }
}
