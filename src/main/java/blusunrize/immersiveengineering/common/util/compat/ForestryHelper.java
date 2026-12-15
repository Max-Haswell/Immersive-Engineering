package blusunrize.immersiveengineering.common.util.compat;

import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.common.IEContent;
import cpw.mods.fml.common.registry.GameRegistry;
import forestry.api.core.ForestryAPI;

public class ForestryHelper extends IECompatModule
{
	@Override
	public void preInit()
	{
	}

	@Override
	public void init()
	{
	}

	@Override
	public void postInit()
	{
		// Forestry 1.7.10 registers the compound fertilizer under this name.
		ItemStack fertilizer = GameRegistry.findItemStack("Forestry", "fertilizerCompound", 1);
		if (fertilizer != null && fertilizer.getItem() != null && fertilizer.stackSize > 0)
			GardenClocheFertilizer.registerExactIfAbsent(fertilizer, 1.5f);
		ForestryHoneyRecipes.register();

		if(ForestryAPI.activeMode!=null)
			ForestryBiodieselFuel.register(IEContent.fluidBiodiesel, ForestryAPI.activeMode.getFloatSetting("fuel.biomass.biogas"));
	
		LegacyModChemthrowerEffects.forestry();
	}
}