package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.item.ItemStack;

public class TConstructHelper extends IECompatModule
{
	@Override
	public void preInit()
	{
	}

	@Override
	public void init()
	{
		IERecipes.addOreDictAlloyingRecipe("ingotAluminumBrass",4, "Copper", 100,512, "dustAluminum","dustAluminum","dustAluminum");

		IERecipes.addOredictRecipe(new ItemStack(IEContent.blockClothDevice, 2,0), " F ","FTF"," S ", 'F',"fabricHemp", 'T',"torchStone", 'S',"slabTreatedWood");

		LegacyModChemthrowerEffects.tConstruct();
		
		TConstructProjectiles.register();
	}

	@Override
	public void postInit()
	{
		GardenClocheTConstruct.register();
		TConstructProjectiles.register();
		TConstructAlloys.register();
		TConstructAluminumBrass.register();
		// TConstruct 1.7.10 does not itself promise a clay fluid; another mod may provide it.
		net.minecraftforge.fluids.Fluid clay=net.minecraftforge.fluids.FluidRegistry.getFluid("clay");
		if(clay!=null && IEContent.fluidConcrete!=null)
			blusunrize.immersiveengineering.common.blocks.metal.MixerConcreteRecipe.registerClay(
				new net.minecraftforge.fluids.FluidStack(clay,500),new net.minecraftforge.fluids.FluidStack(IEContent.fluidConcrete,500),
				new ItemStack(net.minecraft.init.Blocks.gravel));
	}

}
