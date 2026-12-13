package net.minecraftforge.event;
import java.util.List;import net.minecraft.entity.player.EntityPlayer;import net.minecraftforge.common.util.*;import net.minecraftforge.event.world.BlockEvent;
public class ForgeEventFactory {
 public static boolean cancel,fail;public static int calls;public static Runnable hook;public static List<BlockSnapshot> last;public static ForgeDirection side;
 public static BlockEvent.MultiPlaceEvent onPlayerMultiBlockPlace(EntityPlayer p,List<BlockSnapshot> snapshots,ForgeDirection direction){calls++;last=snapshots;side=direction;if(hook!=null)hook.run();if(fail)throw new IllegalStateException();BlockEvent.MultiPlaceEvent e=new BlockEvent.MultiPlaceEvent();e.cancelled=cancel;return e;}
}
