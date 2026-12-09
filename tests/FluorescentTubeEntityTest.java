import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.world.World;import net.minecraft.entity.player.EntityPlayer;import net.minecraft.item.ItemStack;import net.minecraft.util.DamageSource;
public class FluorescentTubeEntityTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  final World w=new World();final EntityPlayer p=new EntityPlayer(w);p.held=new ItemStack();final EntityFluorescentTube t=new EntityFluorescentTube(w);t.posX=10;t.posY=30;t.posZ=10;
  check(t.interactFirst(p) && t.getTubeAngle()==1);p.distance=Double.NaN;check(!t.interactFirst(p));p.distance=0;
  Protection.interact=new Runnable(){public void run(){t.posX=11;}};check(!t.interactFirst(p));Protection.interact=null;t.posX=10;
  Protection.interact=new Runnable(){public void run(){w.loaded=false;}};check(!t.interactFirst(p));Protection.interact=null;w.loaded=true;
  Protection.damage=new Runnable(){public void run(){p.held.count++;}};check(!t.interactFirst(p));Protection.damage=null;p.held.count=1;
  Protection.damage=new Runnable(){public void run(){t.posX=11;}};check(!t.attackEntityFrom(new DamageSource(p),1) && !t.isDead);Protection.damage=null;t.posX=10;
  w.spawnHook=new Runnable(){public void run(){check(t.isDead);check(!t.attackEntityFrom(new DamageSource(p),1));}};
  check(t.attackEntityFrom(new DamageSource(p),1) && t.isDead && w.spawned==1);
  final EntityFluorescentTube t2=new EntityFluorescentTube(w);t2.posY=30;w.spawnHook=null;w.spawnThrows=true;
  check(t2.attackEntityFrom(new DamageSource(p),1) && t2.isDead && w.spawned==2);
  check(!t2.attackEntityFrom(new DamageSource(p),1) && w.spawned==2);
 }
}
