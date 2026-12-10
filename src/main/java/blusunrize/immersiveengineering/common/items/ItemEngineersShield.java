/* Shield design by BluSunrize, adapted from Immersive Engineering 1.12.2. */
package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.common.gui.IESlot;
import cofh.api.energy.IEnergyContainerItem;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.StatCollector;
import java.util.List;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/** Main-hand adaptation: 1.7.10 has no offhand and its native block action is omnidirectional. */
public final class ItemEngineersShield extends ItemUpgradeableTool implements IEnergyContainerItem, IShaderEquipableItem
{
	public static ItemEngineersShield instance;
	private static final int USE_DURATION = 72000;
	private final ShieldUseTracker<EntityPlayer, ItemStack> shieldUse = new ShieldUseTracker<EntityPlayer, ItemStack>();
	private ItemEngineersShield()
	{
		super("engineersShield", 1, "SHIELD");
		setMaxDamage(1024);
	}
	public static void register() { instance = new ItemEngineersShield(); }
	@Override public int getInternalSlots(ItemStack stack) { return 3; }
	@Override public boolean canModify(ItemStack stack) { return true; }
	@Override public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory inventory)
	{
		return new Slot[]{new IESlot.Upgrades(container, inventory, 0, 80, 32, "SHIELD", stack, true),
				new IESlot.Upgrades(container, inventory, 1, 100, 32, "SHIELD", stack, true),
				new IESlot.Shader(container, inventory, 2, 130, 32, stack)};
	}
	@Override public String getShaderType() { return "shield"; }
	@Override public ItemStack getShaderItem(ItemStack stack) { return getContainedItems(stack)[2]; }
	@Override public void setShaderItem(ItemStack stack, ItemStack shader)
	{
		ItemStack[] items = getContainedItems(stack);
		items[2] = shader;
		setContainedItems(stack, items);
	}
	private boolean powered(ItemStack stack) { return getUpgrades(stack).getBoolean("flash") || getUpgrades(stack).getBoolean("shock"); }
	private static void energy(ItemStack stack, int amount)
	{
		if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setInteger("energy", Math.max(0, Math.min(1600, amount)));
	}
	@Override public int getMaxEnergyStored(ItemStack stack) { return powered(stack) ? 1600 : 0; }
	@Override public int getEnergyStored(ItemStack stack) { return stack.hasTagCompound() ? Math.max(0, Math.min(getMaxEnergyStored(stack), stack.getTagCompound().getInteger("energy"))) : 0; }
	@Override public int receiveEnergy(ItemStack stack, int amount, boolean simulate)
	{
		int stored = getEnergyStored(stack), added = Math.min(Math.max(0, amount), getMaxEnergyStored(stack) - stored);
		if (!simulate && added > 0) energy(stack, stored + added);
		return added;
	}
	@Override public int extractEnergy(ItemStack stack, int amount, boolean simulate)
	{
		int stored = getEnergyStored(stack), removed = Math.min(Math.max(0, amount), stored);
		if (!simulate && removed > 0) energy(stack, stored - removed);
		return removed;
	}
	@Override public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held)
	{
		if (world.isRemote || !stack.hasTagCompound()) return;
		if (entity instanceof EntityPlayer && held && ((EntityPlayer)entity).isUsingItem()) return;
		NBTTagCompound nbt = stack.getTagCompound();
		for (String name : new String[]{"shieldFlashCooldown", "shieldShockCooldown"})
		{
			boolean installed = getUpgrades(stack).getBoolean(name.equals("shieldFlashCooldown") ? "flash" : "shock");
			int remaining = Math.max(0, Math.min(40, nbt.getInteger(name)));
			if (installed && remaining > 0 && extractEnergy(stack, 20, true) == 20)
			{
				extractEnergy(stack, 20, false);
				nbt.setInteger(name, remaining - 1);
			}
		}
	}
	@Override public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced)
	{
		if (powered(stack)) lines.add(StatCollector.translateToLocalFormatted("desc.ImmersiveEngineering.info.energyStored", getEnergyStored(stack)+"/1600"));
	}
	private boolean ready(ItemStack stack, String upgrade, String cooldown)
	{
		return getUpgrades(stack).getBoolean(upgrade) && (!stack.hasTagCompound() || stack.getTagCompound().getInteger(cooldown) <= 0);
	}
	private static void cooldown(ItemStack stack, String key)
	{
		if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setInteger(key, 40);
	}
	private static boolean allowed(EntityPlayer player, Entity target)
	{
		// Conservatively exclude players: a potion effect bypasses vanilla PvP damage checks.
		return target != player && !(target instanceof EntityPlayer) && !Protection.cantDamage(player, target);
	}
	private void triggerUpgrades(ItemStack stack, EntityPlayer player, LivingAttackEvent event, Vec3 look)
	{
		if (event.ammount < 3) return;
		if (ready(stack, "flash", "shieldFlashCooldown"))
		{
			cooldown(stack, "shieldFlashCooldown");
			AxisAlignedBB box = player.boundingBox.expand(9, 9, 9);
			for (Object candidate : player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box))
			{
				EntityLivingBase target = (EntityLivingBase)candidate;
				double dx = target.posX-player.posX, dz = target.posZ-player.posZ;
				double horizontal = Math.sqrt(dx*dx+dz*dz), direction = Math.sqrt(look.xCoord*look.xCoord+look.zCoord*look.zCoord);
				if (player.getDistanceSqToEntity(target) > 81 || horizontal < .001 || direction < .001
						|| (look.xCoord*dx+look.zCoord*dz) / (horizontal*direction) < .7071067
						|| !player.canEntityBeSeen(target) || !allowed(player, target)) continue;
				target.addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 1));
				if (target instanceof EntityLiving) ((EntityLiving)target).setAttackTarget(null);
			}
		}
		if (ready(stack, "shock", "shieldShockCooldown"))
		{
			Entity direct = event.source.getSourceOfDamage(), attacker = event.source.getEntity();
			boolean projectile = event.source.isProjectile() && direct != null && allowed(player, direct);
			boolean melee = attacker instanceof EntityLivingBase && player.getDistanceSqToEntity(attacker) < 4 && allowed(player, attacker);
			if (projectile || melee)
			{
				// Set before damage, so two shields cannot recursively trigger each other.
				cooldown(stack, "shieldShockCooldown");
				if (projectile) direct.setDead();
				if (melee) attacker.attackEntityFrom(new EntityDamageSource("flux", player), 2f);
			}
		}
	}
	@Override public int getMaxItemUseDuration(ItemStack stack) { return USE_DURATION; }
	// Do not use EnumAction.block: vanilla 1.7 halves attacks from behind as well.
	@Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.none; }
	@Override public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if (!world.isRemote) shieldUse.clear(player);
		player.setItemInUse(stack, USE_DURATION);
		return stack;
	}
	@Override public void onUsingTick(ItemStack stack, EntityPlayer player, int count)
	{
		if (!player.worldObj.isRemote) shieldUse.record(player, stack, player.worldObj, player.worldObj.getTotalWorldTime(), count);
	}
	@Override public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int count)
	{
		if (!world.isRemote) shieldUse.clear(player);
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
		if (held == null || held.getItem() != this || !player.isUsingItem()
				|| !shieldUse.ready(player, held, player.worldObj, player.worldObj.getTotalWorldTime(), USE_DURATION, 5)) return;
		Entity attacker = event.source.getSourceOfDamage();
		if (attacker == null) return;
		Vec3 look = player.getLookVec();
		if (look == null || !ShieldBlockRules.facesAttack(look.xCoord, look.zCoord, attacker.posX-player.posX, attacker.posZ-player.posZ)) return;
		event.setCanceled(true);
		triggerUpgrades(held, player, event, look);
		int wear = ShieldBlockRules.durabilityCost(event.ammount);
		if (wear > 0)
		{
			held.damageItem(wear, player);
			if (held.stackSize <= 0) { player.destroyCurrentEquippedItem(); player.clearItemInUse(); }
		}
	}
}
