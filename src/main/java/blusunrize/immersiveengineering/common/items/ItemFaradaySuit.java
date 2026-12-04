package blusunrize.immersiveengineering.common.items;

import java.util.List;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

/** 1.7.10 adaptation: a complete suit protects from damage of type flux. */
public final class ItemFaradaySuit extends ItemArmor
{
	private static final ArmorMaterial MATERIAL = EnumHelper.addArmorMaterial("IE_FARADAY", 1, new int[]{1, 2, 3, 1}, 0);
	public static Item helmet, chestplate, leggings, boots;

	private ItemFaradaySuit(int type) { super(MATERIAL, 0, type); }

	public static void register()
	{
		helmet = create(0, "faradayHelmet");
		chestplate = create(1, "faradayChestplate");
		leggings = create(2, "faradayLeggings");
		boots = create(3, "faradayBoots");
	}

	private static Item create(int type, String name)
	{
		ItemFaradaySuit item = new ItemFaradaySuit(type);
		item.setUnlocalizedName(ImmersiveEngineering.MODID + "." + name);
		item.setTextureName("immersiveengineering:" + name);
		item.setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	public static boolean protects(EntityLivingBase entity, DamageSource source)
	{
		if (entity == null || source == null) return false;
		Item[] expected = {boots, leggings, chestplate, helmet};
		int pieces = 0;
		for (int i = 0; i < expected.length; i++)
		{
			ItemStack armor = entity.getEquipmentInSlot(i + 1);
			if (armor != null && expected[i] != null && armor.getItem() == expected[i]) pieces |= 1 << i;
		}
		return FaradayDamageRules.blocks(source.getDamageType(), pieces);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
	{
		return "immersiveengineering:textures/models/armor/faraday_layer_" + (armorType == 2 ? "2" : "1") + ".png";
	}

	@Override
	public boolean getIsRepairable(ItemStack armor, ItemStack material)
	{
		if (material == null) return false;
		int plate = OreDictionary.getOreID("plateAluminum");
		for (int id : OreDictionary.getOreIDs(material)) if (id == plate) return true;
		return false;
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced)
	{
		lines.add(StatCollector.translateToLocal("desc.ImmersiveEngineering.faraday.scope"));
	}
}
