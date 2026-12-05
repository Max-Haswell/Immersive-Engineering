package blusunrize.immersiveengineering.common.blocks.multiblocks;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
public class MixerDisassembly { public static int calls; public static boolean dismantle(World w,TileEntityMixer t,EntityPlayer p){calls++;return true;} }
