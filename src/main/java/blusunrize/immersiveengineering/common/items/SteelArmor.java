package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

/** Steel armor for Forge 1.7.10. */
public final class SteelArmor extends ItemArmor
{
	// Forge 1.7.10 orders armor values as helmet, chestplate, leggings, boots.
	private static final ArmorMaterial STEEL = EnumHelper.addArmorMaterial("IE_STEEL_ARMOR", 21, new int[]{2, 7, 6, 2}, 10);
	public static Item helmet, chestplate, leggings, boots;

	private SteelArmor(int type)
	{
		super(STEEL, 0, type);
	}

	public static void register()
	{
		helmet = create(0, "steelHelmet");
		chestplate = create(1, "steelChestplate");
		leggings = create(2, "steelLeggings");
		boots = create(3, "steelBoots");
	}

	private static Item create(int type, String name)
	{
		SteelArmor item = new SteelArmor(type);
		item.setUnlocalizedName(ImmersiveEngineering.MODID + "." + name);
		item.setTextureName("immersiveengineering:" + name);
		item.setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
	{
		return "immersiveengineering:textures/models/armor/steel_layer_" + (armorType == 2 ? "2" : "1") + ".png";
	}

	@Override
	public boolean getIsRepairable(ItemStack armor, ItemStack material)
	{
		if (material == null) return false;
		int steelId = OreDictionary.getOreID("ingotSteel");
		for (int id : OreDictionary.getOreIDs(material))
			if (id == steelId) return true;
		return false;
	}
}
