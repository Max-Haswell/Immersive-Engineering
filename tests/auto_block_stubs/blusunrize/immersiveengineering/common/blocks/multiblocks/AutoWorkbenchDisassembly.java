package blusunrize.immersiveengineering.common.blocks.multiblocks;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
public class AutoWorkbenchDisassembly { public static int calls; public static boolean dismantle(World w,TileEntityAutoWorkbench t,EntityPlayer p){calls++;return true;} }
