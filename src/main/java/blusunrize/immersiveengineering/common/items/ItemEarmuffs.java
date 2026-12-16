package blusunrize.immersiveengineering.common.items;

import java.util.List;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.model.ModelBiped;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import blusunrize.immersiveengineering.client.models.ModelEarmuffs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StatCollector;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

/** Hearing protection worn in the head slot. */
public final class ItemEarmuffs extends ItemArmor
{
	private static final ArmorMaterial MATERIAL = EnumHelper.addArmorMaterial("IE_EARMUFFS", 5, new int[]{0, 0, 0, 0}, 0);
	public static ItemEarmuffs instance;

	private ItemEarmuffs()
	{
		super(MATERIAL, 0, 0);
		setUnlocalizedName(ImmersiveEngineering.MODID + ".earmuffs");
		setTextureName("immersiveengineering:earmuffs");
		setCreativeTab(ImmersiveEngineering.creativeTab);
		setMaxDamage(0);
		setMaxStackSize(1);
		GameRegistry.registerItem(this, "earmuffs");
	}

	public static void register() { instance = new ItemEarmuffs(); }

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced)
	{
		lines.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.earmuffs.scope"));
		lines.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.earmuffs.dye"));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot)
	{
		ModelEarmuffs model = new ModelEarmuffs(.0625f, 0, 64, 32, EarmuffColour.get(stack));
		model.isChild = entity.isChild();
		model.isSneak = entity.isSneaking();
		model.isRiding = entity.isRiding();
		return model;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int renderPass)
	{
		return EarmuffColour.get(stack);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
	{
		return "immersiveengineering:textures/models/armor/earmuffs_layer_1.png";
	}
}
