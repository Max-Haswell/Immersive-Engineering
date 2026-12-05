/* Shield design by BluSunrize, adapted from Immersive Engineering 1.12.2. */
package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/** Main-hand adaptation: 1.7.10 has no offhand and its native block action is omnidirectional. */
public final class ItemEngineersShield extends Item
{
	public static ItemEngineersShield instance;
	private static final int USE_DURATION = 72000;
	private ItemEngineersShield()
	{
		setUnlocalizedName(ImmersiveEngineering.MODID + ".engineersShield");
		setTextureName("immersiveengineering:shield");
		setCreativeTab(ImmersiveEngineering.creativeTab);
		setMaxStackSize(1);
		setMaxDamage(1024);
		GameRegistry.registerItem(this, "engineersShield");
	}
	public static void register() { instance = new ItemEngineersShield(); }
	@Override public int getMaxItemUseDuration(ItemStack stack) { return USE_DURATION; }
	// Do not use EnumAction.block: vanilla 1.7 halves attacks from behind as well.
	@Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.none; }
	@Override public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		player.setItemInUse(stack, USE_DURATION);
		return stack;
	}
	@Override public boolean getIsRepairable(ItemStack shield, ItemStack material) { return Utils.compareToOreName(material, "ingotSteel"); }

	/** The Forge attack hook runs before armor or vanilla blocking. Canceled attacks never wear the shield. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onAttack(LivingAttackEvent event)
	{
		if (!(event.entityLiving instanceof EntityPlayer) || event.entityLiving.worldObj.isRemote || event.source == null
				|| event.source.isUnblockable() || !(event.ammount > 0) || Float.isNaN(event.ammount)) return;
		EntityPlayer player = (EntityPlayer)event.entityLiving;
		ItemStack held = player.getCurrentEquippedItem();
		if (held == null || held.getItem() != this || player.getItemInUse() != held || player.getItemInUseCount() <= 0
				|| USE_DURATION - player.getItemInUseCount() < 5) return;
		Entity attacker = event.source.getSourceOfDamage();
		if (attacker == null) return;
		Vec3 look = player.getLookVec();
		if (look == null || !ShieldBlockRules.facesAttack(look.xCoord, look.zCoord, attacker.posX-player.posX, attacker.posZ-player.posZ)) return;
		event.setCanceled(true);
		int wear = ShieldBlockRules.durabilityCost(event.ammount);
		if (wear > 0)
		{
			held.damageItem(wear, player);
			if (held.stackSize <= 0) { player.destroyCurrentEquippedItem(); player.clearItemInUse(); }
		}
	}
}
