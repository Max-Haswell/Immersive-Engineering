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
		if (side != 1 || stack.stackSize <= 0 || y+1 >= world.getActualHeight() || !world.blockExists(x, y+1, z)
				|| !player.canPlayerEdit(x, y+1, z, side, stack) || !world.isAirBlock(x, y+1, z)) return false;
		if (world.isRemote) return true;
		if (Protection.cantBreak(player, x, y+1, z) || Protection.cantInteract(player, stack, x, y+1, z, side)) return false;
		EntityFluorescentTube tube = new EntityFluorescentTube(world);
		tube.setPosition(x + hitX, y + 1, z + hitZ);
		tube.rotationYaw = player.rotationYaw;
		tube.setColor(getColor(stack));
		if (!world.checkNoEntityCollision(tube.boundingBox) || !world.getCollidingBoundingBoxes(tube, tube.boundingBox).isEmpty() || !world.spawnEntityInWorld(tube)) return false;
		if (!player.capabilities.isCreativeMode) stack.stackSize--;
		return true;
	}
}
