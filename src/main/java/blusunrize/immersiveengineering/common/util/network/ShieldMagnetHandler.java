package blusunrize.immersiveengineering.common.util.network;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import blusunrize.immersiveengineering.common.items.ItemEngineersShield;
import blusunrize.immersiveengineering.common.items.ShieldMagnetRules;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Netty only enqueues UUIDs. All inventory operations run on the player's server tick. */
public final class ShieldMagnetHandler
{
	private static final ConcurrentHashMap<UUID, Boolean> REQUESTS = new ConcurrentHashMap<UUID, Boolean>();
	private static final String RETURN_SLOT = "ieShieldMagnetReturn";
	public static void request(UUID id)
	{
		if (id != null && REQUESTS.size() < 4096) REQUESTS.put(id, Boolean.TRUE);
	}
	@SubscribeEvent public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { REQUESTS.remove(event.player.getUniqueID()); }
	@SubscribeEvent public void onTick(TickEvent.PlayerTickEvent event)
	{
		if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END || REQUESTS.remove(event.player.getUniqueID()) == null) return;
		toggle(event.player);
	}
	private static boolean isMagnetic(ItemStack stack)
	{
		return stack != null && stack.stackSize == 1 && stack.getItem() instanceof ItemEngineersShield
				&& ((ItemEngineersShield)stack.getItem()).getUpgrades(stack).getBoolean("magnet");
	}
	private static void toggle(EntityPlayer player)
	{
		if (!player.isEntityAlive() || player.openContainer != player.inventoryContainer || player.inventory.getItemStack() != null
				|| player.getItemInUseCount() > 0 || player.inventory.mainInventory.length < 36) return;
		int selected = player.inventory.currentItem;
		if (selected < 0 || selected >= 9) return;
		ItemStack held = player.inventory.mainInventory[selected];
		boolean shieldInHand = held != null && held.getItem() instanceof ItemEngineersShield;
		boolean magnetic = isMagnetic(held);
		int saved = held != null && held.hasTagCompound() && held.getTagCompound().hasKey(RETURN_SLOT)
				? held.getTagCompound().getInteger(RETURN_SLOT) : -1;
		boolean[] candidates = new boolean[36];
		if (!shieldInHand)
			for (int i = 0; i < 36; i++)
			{
				ItemStack candidate = player.inventory.mainInventory[i];
				// A player may have moved the shield manually after summoning it. Its old
				// return slot is stale in that case and must not prevent summoning it again.
				candidates[i] = isMagnetic(candidate);
			}
		int other = ShieldMagnetRules.destination(selected, shieldInHand, magnetic, saved, candidates);
		if (other < 0) return;
		ItemStack otherStack = player.inventory.mainInventory[other];
		ItemStack shield = shieldInHand ? held : otherStack;
		if (!shield.hasTagCompound()) shield.setTagCompound(new NBTTagCompound());
		if (shieldInHand) shield.getTagCompound().removeTag(RETURN_SLOT);
		else shield.getTagCompound().setInteger(RETURN_SLOT, other);
		player.inventory.mainInventory[selected] = otherStack;
		player.inventory.mainInventory[other] = held;
		player.inventory.markDirty();
		player.inventoryContainer.detectAndSendChanges();
	}
}
