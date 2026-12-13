package net.minecraftforge.common;
import net.minecraft.world.World;import net.minecraft.entity.player.EntityPlayerMP;import net.minecraftforge.event.world.BlockEvent;
public class ForgeHooks {
 public static boolean cancel,fail;public static int calls,x,y,z;public static Runnable hook;
 public static BlockEvent.BreakEvent onBlockBreakEvent(World w,Object mode,EntityPlayerMP p,int a,int b,int c){calls++;x=a;y=b;z=c;if(hook!=null)hook.run();if(fail)throw new IllegalStateException();BlockEvent.BreakEvent e=new BlockEvent.BreakEvent();e.cancelled=cancel;return e;}
}
