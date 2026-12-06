package blusunrize.immersiveengineering.common.items;

import java.util.List;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import cofh.api.energy.IEnergyContainerItem;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.model.ModelBiped;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import blusunrize.immersiveengineering.client.models.ModelPowerpack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

/** Wearable RF storage independently adapted to Forge 1.7.10. */
public final class ItemPowerpack extends ItemArmor implements IEnergyContainerItem
{
	private static final int CAPACITY = 100000;
	private static final int PER_ITEM = 256;
	private boolean charging;
	private static final ArmorMaterial MATERIAL = EnumHelper.addArmorMaterial("IE_POWERPACK", 5, new int[]{0, 0, 0, 0}, 0);
	public static ItemPowerpack instance;

	private ItemPowerpack()
	{
		super(MATERIAL, 0, 1);
		setUnlocalizedName(ImmersiveEngineering.MODID + ".powerpack");
		setTextureName("immersiveengineering:powerpack");
		setCreativeTab(ImmersiveEngineering.creativeTab);
		setMaxDamage(0);
		setMaxStackSize(1);
		GameRegistry.registerItem(this, "powerpack");
	}

	public static void register() { instance = new ItemPowerpack(); }

	@Override
	@SideOnly(Side.CLIENT)
	public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot)
	{
		ModelPowerpack model = new ModelPowerpack(.0625f, 0, 64, 32);
		model.isChild = entity.isChild();
		model.isSneak = entity.isSneaking();
		model.isRiding = entity.isRiding();
		return model;
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
	{
		return "immersiveengineering:textures/models/armor/powerpack_layer_1.png";
	}

	@Override
	public void onArmorTick(final World world, final EntityPlayer player, final ItemStack pack)
	{
		if (world.isRemote) return;
		if (charging || player == null || pack == null || player.worldObj != world || player.getEquipmentInSlot(3) != pack) return;
		charging = true;
		try
		{
			for (int slot = 0; slot < 5; slot++)
			{
				final int targetSlot=slot;
				ItemStack target=player.getEquipmentInSlot(slot);
				if (target == null || target == pack || target.stackSize != 1 || !(target.getItem() instanceof IEnergyContainerItem)) continue;
				final ItemStack[] expectedPack={pack.copy()};
				PowerpackCharge.transfer(new PowerpackCharge.Context()
				{
					public boolean valid() { return player.worldObj==world && !player.isDead && player.getEquipmentInSlot(3)==pack
							&& ItemStack.areItemStacksEqual(pack,expectedPack[0]); }
					public int available() { return getEnergyStored(pack); }
					public boolean reserve(int amount)
					{
						int energy=getEnergyStored(pack);
						if (!valid() || amount<=0 || amount>energy) return false;
						setEnergy(pack,energy-amount); expectedPack[0]=pack.copy(); return true;
					}
					public ItemStack current() { return player.getEquipmentInSlot(targetSlot); }
					public void replace(ItemStack value) { player.setCurrentItemOrArmor(targetSlot,value); player.inventory.markDirty(); }
				}, PER_ITEM);
				if (player.worldObj!=world || player.isDead || player.getEquipmentInSlot(3)!=pack || getEnergyStored(pack)<=0) break;
			}
		}
		finally { charging = false; }
	}

	private static void setEnergy(ItemStack stack, int energy)
	{
		if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setInteger("energy", Math.max(0, Math.min(CAPACITY, energy)));
	}

	@Override public int receiveEnergy(ItemStack stack, int requested, boolean simulate)
	{
		int stored = getEnergyStored(stack);
		int accepted = Math.min(Math.max(0, requested), CAPACITY - stored);
		if (!simulate && accepted > 0) setEnergy(stack, stored + accepted);
		return accepted;
	}
	@Override public int extractEnergy(ItemStack stack, int requested, boolean simulate)
	{
		int stored = getEnergyStored(stack);
		int extracted = Math.min(Math.max(0, requested), stored);
		if (!simulate && extracted > 0) setEnergy(stack, stored - extracted);
		return extracted;
	}
	@Override public int getEnergyStored(ItemStack stack)
	{
		return stack.hasTagCompound() ? Math.max(0, Math.min(CAPACITY, stack.getTagCompound().getInteger("energy"))) : 0;
	}
	@Override public int getMaxEnergyStored(ItemStack stack) { return CAPACITY; }

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced)
	{
		lines.add(StatCollector.translateToLocalFormatted("desc.ImmersiveEngineering.info.energyStored", getEnergyStored(stack) + "/" + CAPACITY));
	}
}
