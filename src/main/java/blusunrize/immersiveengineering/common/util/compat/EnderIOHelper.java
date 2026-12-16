package blusunrize.immersiveengineering.common.util.compat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.common.IERecipes;
import cpw.mods.fml.common.registry.GameRegistry;

public class EnderIOHelper extends IECompatModule
{
	@Override
	public void preInit()
	{
	}

	@Override
	public void init()
	{
		IERecipes.addOreDictAlloyingRecipe("ingotElectricalSteel",1, "Iron", 400,512, "dustCoal","itemSilicon");
		IERecipes.addOreDictAlloyingRecipe("ingotEnergeticAlloy",1, "Gold", 200,512, "dustRedstone","dustGlowstone");
		Item itemPowder = GameRegistry.findItem("EnderIO", "itemPowderIngot");
		Object dustEnderPearl = ApiUtils.isExistingOreName("dustEnderPearl")?"dustEnderPearl": itemPowder==null?null:new ItemStack(itemPowder,1,5);
		if(dustEnderPearl!=null)
		{
			IERecipes.addOreDictAlloyingRecipe("ingotPhasedGold",1, "EnergeticAlloy", 200,512, dustEnderPearl);
			IERecipes.addOreDictAlloyingRecipe("ingotPhasedIron",1, "Iron", 200,512, dustEnderPearl);
		}
		IERecipes.addOreDictAlloyingRecipe("ingotSoularium",1, "Gold", 200,512, net.minecraft.init.Blocks.soul_sand);
		IERecipes.addOreDictAlloyingRecipe("ingotConductiveIron",1, "Iron", 100,512, "dustRedstone");
		IERecipes.addOreDictAlloyingRecipe("ingotDarkSteel",1, "Iron", 400,512, "dustCoal","dustObsidian");

		LegacyModChemthrowerEffects.enderIO();
	}

	@Override
	public void postInit()
	{
		EnderIOArcRecipes.register();
		EnderIOLateAlloys.register();
	}
}