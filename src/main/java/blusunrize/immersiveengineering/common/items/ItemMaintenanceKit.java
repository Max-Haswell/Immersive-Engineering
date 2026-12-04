package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Lib;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Portable interface for existing upgradeable tools. */
public final class ItemMaintenanceKit extends ItemIEBase
{
	public static ItemMaintenanceKit instance;
	private ItemMaintenanceKit() { super("maintenanceKit", 1); }
	public static void register() { instance = new ItemMaintenanceKit(); }

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if (!world.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_MaintenanceKit, world, 0, 0, 0);
		return stack;
	}
}
