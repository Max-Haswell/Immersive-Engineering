import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
public class FluorescentTubePlacementTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static boolean place(ItemFluorescentTube item,ItemStack stack,EntityPlayer p,World w,float x,float z){return item.onItemUse(stack,p,w,10,20,30,1,x,1,z);}
 public static void main(String[] args){
  ItemFluorescentTube.register(); ItemFluorescentTube item=ItemFluorescentTube.instance;
  World w=new World();EntityPlayer p=new EntityPlayer();p.worldObj=w;ItemStack stack=new ItemStack();
  check(!place(item,stack,p,w,Float.NaN,.5f)); check(!place(item,stack,p,w,1.1f,.5f));
  p.distance=65;check(!place(item,stack,p,w,.5f,.5f));p.distance=0;
  World other=new World();check(!place(item,stack,p,other,.5f,.5f));
  Protection.denied=World.key(11,22,30);check(!place(item,stack,p,w,.9f,.5f));
  Protection.denied="";w.unloaded.add(World.key(11,21,30));check(!place(item,stack,p,w,.9f,.5f));w.unloaded.clear();
  Protection.denied=World.key(10,22,30);check(!place(item,stack,p,w,.5f,.5f));Protection.denied="";
  w.collision=true;check(!place(item,stack,p,w,.5f,.5f));w.collision=false;
  check(!w.spawned && stack.stackSize==1);
  check(place(item,stack,p,w,.5f,.5f) && w.spawned && stack.stackSize==0);
  stack.stackSize=1;w.spawned=false;w.isRemote=true;check(place(item,stack,p,w,.5f,.5f) && !w.spawned && stack.stackSize==1);
 }
}
