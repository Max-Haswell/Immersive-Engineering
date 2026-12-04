package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

/** Steel tools independently implemented for Forge 1.7.10. */
public final class SteelTools
{
	// Match the steel material's basic values from IE 1.12.2.
	private static final Item.ToolMaterial STEEL = EnumHelper.addToolMaterial("IE_STEEL", 2, 641, 7.0f, 2.5f, 10);

	public static Item pickaxe, axe, shovel, hoe, sword;

	private SteelTools() {}

	public static void register()
	{
		pickaxe = register(new Pickaxe(), "steelPickaxe");
		axe = register(new Axe(), "steelAxe");
		shovel = register(new Shovel(), "steelShovel");
		hoe = register(new Hoe(), "steelHoe");
		sword = register(new Sword(), "steelSword");
	}

	private static Item register(Item item, String name)
	{
		item.setUnlocalizedName(ImmersiveEngineering.MODID + "." + name);
		item.setTextureName("immersiveengineering:" + name);
		item.setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	private static boolean isSteel(ItemStack stack)
	{
		if (stack == null) return false;
		int steelId = OreDictionary.getOreID("ingotSteel");
		for (int id : OreDictionary.getOreIDs(stack))
			if (id == steelId) return true;
		return false;
	}

	private static class Pickaxe extends ItemPickaxe
	{
		Pickaxe() { super(STEEL); }
		@Override public boolean getIsRepairable(ItemStack tool, ItemStack material) { return isSteel(material); }
	}
	private static class Axe extends ItemAxe
	{
		Axe() { super(STEEL); }
		@Override public boolean getIsRepairable(ItemStack tool, ItemStack material) { return isSteel(material); }
	}
	private static class Shovel extends ItemSpade
	{
		Shovel() { super(STEEL); }
		@Override public boolean getIsRepairable(ItemStack tool, ItemStack material) { return isSteel(material); }
	}
	private static class Hoe extends ItemHoe
	{
		Hoe() { super(STEEL); }
		@Override public boolean getIsRepairable(ItemStack tool, ItemStack material) { return isSteel(material); }
	}
	private static class Sword extends ItemSword
	{
		Sword() { super(STEEL); }
		@Override public boolean getIsRepairable(ItemStack tool, ItemStack material) { return isSteel(material); }
	}
}
