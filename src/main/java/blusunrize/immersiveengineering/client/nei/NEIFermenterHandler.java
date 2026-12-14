package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.FermenterRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.gui.GuiFermenter;
import blusunrize.immersiveengineering.common.util.Utils;
import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

public class NEIFermenterHandler extends TemplateRecipeHandler
{
	public class CachedFermenterRecipe extends CachedRecipe
	{
		PositionedStack input;
		PositionedStack output;
		FluidStack fluid;
		public int time;
		public CachedFermenterRecipe(FermenterRecipe recipe)
		{
			Object in = FluidProducerNEI.input(recipe.input);
			input = new PositionedStack(in, 19,9);
			if(recipe.output!=null)
				output = new PositionedStack(recipe.output, 86,27);
			fluid = recipe.fluid;
			time = recipe.time;
		}
		@Override
		public List<PositionedStack> getIngredients()
		{
			return getCycledIngredients(cycleticks/20, Arrays.asList(input));
		}
		@Override
		public PositionedStack getResult()
		{
			return output;
		}
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass()
	{
		return GuiFermenter.class;
	}
	@Override
	public void loadTransferRects()
	{
		transferRects.add(new RecipeTransferRect(new Rectangle(72,12, 30,14), "ieFermenter"));
		transferRects.add(new RecipeTransferRect(new Rectangle(72,44, 30,14), "ieFermenter"));
	}
	@Override
	public void loadCraftingRecipes(String outputId, Object... results)
	{
		if("item".equals(outputId))
		{
			if(results!=null && results.length>0 && results[0] instanceof ItemStack)loadCraftingRecipes((ItemStack)results[0]);
			return;
		}
		FluidStack query = null;
		if("liquid".equals(outputId) && results!=null && results.length>0 && results[0] instanceof FluidStack)
			query=(FluidStack)results[0];
		for(FermenterRecipe r : DieselHandler.fermenterList)
			if(displayable(r) && (getOverlayIdentifier().equals(outputId)
					|| (query!=null && r.fluid!=null && r.fluid.isFluidEqual(query))))
				this.arecipes.add(new CachedFermenterRecipe(r));
		if(getOverlayIdentifier().equals(outputId) || "liquid".equals(outputId))return;

		super.loadCraftingRecipes(outputId, results);
	}
	private static boolean displayable(FermenterRecipe r)
	{return r!=null && FluidProducerNEI.validRecipe(r.input,r.output,r.fluid,r.time);}
	@Override
	public String getRecipeName()
	{
		return StatCollector.translateToLocal("tile.ImmersiveEngineering.metalMultiblock.fermenter.name");
	}
	@Override
	public String getGuiTexture()
	{
		return "immersiveengineering:textures/gui/fluidProducer.png";
	}
	@Override
	public String getOverlayIdentifier()
	{
		return "ieFermenter";
	}
	@Override
	public int recipiesPerPage()
	{
		return 2;
	}
	@Override
	public void loadCraftingRecipes(ItemStack result)
	{
		if(result==null)return;
		FluidStack fluid=FluidContainerNEILookup.fluid(result);
		for(FermenterRecipe r : DieselHandler.fermenterList)
			if(displayable(r) && ((r.output!=null && Utils.stackMatchesObject(result,r.output))
					|| (fluid!=null && r.fluid!=null && r.fluid.isFluidEqual(fluid))))
				this.arecipes.add(new CachedFermenterRecipe(r));
	}
	@Override
	public void loadUsageRecipes(ItemStack ingredient)
	{
		if(ingredient!=null)
		{
			FermenterRecipe r = DieselHandler.findFermenterRecipe(ingredient);
			if(displayable(r))
				this.arecipes.add(new CachedFermenterRecipe(r));
		}
	}

	@Override
	public boolean keyTyped(GuiRecipe<?> gui, char keyChar, int keyCode, int recipe)
	{
		if(arecipes.isEmpty() || recipe<0)return super.keyTyped(gui, keyChar, keyCode, recipe);
		CachedFermenterRecipe r = (CachedFermenterRecipe) this.arecipes.get(recipe%arecipes.size());
		if(r!=null && r.fluid!=null)
		{
			Point localPoint = GuiDraw.getMousePosition();
			int gl = (gui.width-176)/2;
			int gt = (gui.height-134)/2;
			if(localPoint.x>gl+110 && localPoint.x<=gl+110+16  &&  localPoint.y>gt+(64*(recipe%2))+13 && localPoint.y<=gt+(64*(recipe%2))+13+47)
			{
				if(keyCode==NEIClientConfig.getKeyBinding("gui.recipe"))
				{
					if(GuiCraftingRecipe.openRecipeGui("liquid", new Object[] { r.fluid }))
						return true;
				}
				else if(keyCode==NEIClientConfig.getKeyBinding("gui.usage"))
				{
					if(GuiUsageRecipe.openRecipeGui("liquid", new Object[] { r.fluid }))
						return true;
				}
			}
		}
		return super.keyTyped(gui, keyChar, keyCode, recipe); 		
	}
	@Override
	public boolean mouseClicked(GuiRecipe<?> gui, int button, int recipe)
	{
		if(arecipes.isEmpty() || recipe<0)return super.mouseClicked(gui, button, recipe);
		CachedFermenterRecipe r = (CachedFermenterRecipe) this.arecipes.get(recipe%arecipes.size());
		if(r!=null && r.fluid!=null)
		{
			Point localPoint = GuiDraw.getMousePosition();
			int gl = (gui.width-176)/2;
			int gt = (gui.height-134)/2;
			if(localPoint.x>gl+110 && localPoint.x<=gl+110+16  &&  localPoint.y>gt+(64*(recipe%2))+13 && localPoint.y<=gt+(64*(recipe%2))+13+47)
			{
				if(button==0)
				{
					if(GuiCraftingRecipe.openRecipeGui("liquid", new Object[] { r.fluid }))
						return true;
				}
				else if(button==1)
				{
					if(GuiUsageRecipe.openRecipeGui("liquid", new Object[] { r.fluid }))
						return true;
				}
			}
		}
		return super.mouseClicked(gui, button, recipe);
	}

	@Override
	public List<String> handleTooltip(GuiRecipe<?> gui, List<String> list, int recipe)
	{
		if(arecipes.isEmpty() || recipe<0)return super.handleTooltip(gui, list, recipe);
		CachedFermenterRecipe r = (CachedFermenterRecipe) this.arecipes.get(recipe%arecipes.size());
		if(r!=null)
		{
			Point localPoint = GuiDraw.getMousePosition();
			int gl = (gui.width-176)/2;
			int gt = (gui.height-134)/2;
			if(r.fluid!=null && localPoint.x>gl+110 && localPoint.x<=gl+110+16  &&  localPoint.y>gt+(64*(recipe%2))+13 && localPoint.y<=gt+(64*(recipe%2))+13+47)
			{
				list.add(r.fluid.getLocalizedName());
				list.add(r.fluid.amount+" mB");
			}
			if(localPoint.x>gl+79 && localPoint.x<=gl+79+7  &&  localPoint.y>gt+(64*(recipe%2))+25 && localPoint.y<=gt+(64*(recipe%2))+25+18)
				list.add(r.time+" Ticks");
		}
		return super.handleTooltip(gui, list, recipe);
	}


	@Override
	public void drawBackground(int recipe)
	{
		if(arecipes.isEmpty() || recipe<0)return;
		GL11.glColor4f(1, 1, 1, 1);
		changeTexture(getGuiTexture());
		drawTexturedModalRect(-5,0, 0,8, 176, 68);
		CachedFermenterRecipe r = (CachedFermenterRecipe) this.arecipes.get(recipe%arecipes.size());
		if(r!=null)
		{
			int h = FluidProducerNEI.progress(this.cycleticks,r.time);
			ClientUtils.drawGradientRect(75,26+h, 82,44, 0xffd4d2ab, 0xffc4c29e);

			if(r.fluid!=null)
			{
				h = FluidProducerNEI.level(this.cycleticks,r.fluid.amount);
				ClientUtils.drawRepeatedFluidIcon(r.fluid.getFluid(), 106,13+47-h, 16, h);
				ClientUtils.bindTexture(getGuiTexture());
			}
		}
		drawTexturedModalRect(104,11, 177,31, 20,51);
	}

}