/* Based on Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import com.gamerforea.immersiveengineering.Protection;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.util.MathHelper;

/** Tesla activation still requires the corresponding 1.7.10 electrical systems. */
public final class ItemFluorescentTube extends Item
{
	public static ItemFluorescentTube instance;
	private ItemFluorescentTube()
	{
		setUnlocalizedName(ImmersiveEngineering.MODID + ".fluorescentTube");
		setTextureName("immersiveengineering:fluorescentTube");
		setCreativeTab(ImmersiveEngineering.creativeTab);
		setMaxStackSize(1);
		GameRegistry.registerItem(this, "fluorescentTube");
	}
	public static void register() { instance = new ItemFluorescentTube(); }
	public static int getColor(ItemStack stack)
	{
		if (stack == null || !stack.hasTagCompound() || !stack.getTagCompound().hasKey("rgb")) return 0xffffff;
		NBTTagCompound rgb = stack.getTagCompound().getCompoundTag("rgb");
		return (channel(rgb.getFloat("r")) << 16) | (channel(rgb.getFloat("g")) << 8) | channel(rgb.getFloat("b"));
	}
	private static int channel(float value)
	{
		if (Float.isNaN(value)) return 0;
		return Math.round(Math.max(0f, Math.min(1f, value)) * 255f);
	}
	public static void setColor(ItemStack stack, int color)
	{
		if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
		NBTTagCompound rgb = new NBTTagCompound();
		rgb.setFloat("r", ((color >> 16) & 255) / 255f);
		rgb.setFloat("g", ((color >> 8) & 255) / 255f);
		rgb.setFloat("b", (color & 255) / 255f);
		stack.getTagCompound().setTag("rgb", rgb);
	}
	@Override public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if (stack == null || stack.stackSize <= 0 || player == null || world == null || player.worldObj != world
				|| side != 1 || y < 0 || y >= world.getActualHeight()-2
				|| player.getDistanceSq(x+.5,y+.5,z+.5) > 64
				|| Float.isNaN(hitX) || Float.isInfinite(hitX) || hitX < 0 || hitX > 1
				|| Float.isNaN(hitZ) || Float.isInfinite(hitZ) || hitZ < 0 || hitZ > 1
				|| !world.blockExists(x,y,z) || !world.blockExists(x,y+1,z) || !world.isAirBlock(x,y+1,z)) return false;
		// The tube is .75 blocks wide and 1.75 high. Check every block it overlaps,
		// not just the clicked column, including chunks and region boundaries.
		double px=x+(double)hitX, pz=z+(double)hitZ;
		int minX=MathHelper.floor_double(px-.375), maxX=MathHelper.floor_double(px+.375);
		int minZ=MathHelper.floor_double(pz-.375), maxZ=MathHelper.floor_double(pz+.375);
		for(int bx=minX;bx<=maxX;bx++) for(int bz=minZ;bz<=maxZ;bz++) for(int by=y+1;by<=y+2;by++)
		{
			if(!world.blockExists(bx,by,bz) || !player.canPlayerEdit(bx,by,bz,side,stack)) return false;
			if(!world.isRemote && (Protection.cantBreak(player,bx,by,bz) || Protection.cantInteract(player,stack,bx,by,bz,side))) return false;
		}
		if (world.isRemote) return true;
		EntityFluorescentTube tube = new EntityFluorescentTube(world);
		tube.setPosition(px, y + 1, pz);
		tube.rotationYaw = player.rotationYaw;
		tube.setColor(getColor(stack));
		if (!world.checkNoEntityCollision(tube.boundingBox) || !world.getCollidingBoundingBoxes(tube, tube.boundingBox).isEmpty() || !world.spawnEntityInWorld(tube)) return false;
		if (!player.capabilities.isCreativeMode) stack.stackSize--;
		return true;
	}
}
