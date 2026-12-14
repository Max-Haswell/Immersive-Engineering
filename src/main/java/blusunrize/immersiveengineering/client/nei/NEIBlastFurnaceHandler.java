package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.Utils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

public class NEIBlastFurnaceHandler extends TemplateRecipeHandler
{
	public class CachedBlastFurnaceRecipe extends CachedRecipe
	{
		PositionedStack input;
		PositionedStack output;
		PositionedStack slag;
		public int time;
		List<PositionedStack> fuels = new ArrayList();
		public CachedBlastFurnaceRecipe(BlastFurnaceRecipe recipe)
		{
			Object in = FluidProducerNEI.input(recipe.input);
			input = new PositionedStack(in, 47, 9);
			output = new PositionedStack(recipe.output, 107,9);
			if (recipe.slag!=null)
				slag = new PositionedStack(recipe.slag, 107,45);
			time = recipe.time;

			for(Object fuel : BlastFurnaceRecipe.blastFuels.keySet())
			{
				Object choices=FluidProducerNEI.input(fuel);
				if(choices!=null && BlastFurnaceRecipe.blastFuels.get(fuel)!=null && BlastFurnaceRecipe.blastFuels.get(fuel)>0)
					fuels.add(new PositionedStack(choices,47,45));
			}
		}
		@Override
		public List<PositionedStack> getOtherStacks()
		{
			List<PositionedStack> result=new ArrayList<PositionedStack>();
			if(!fuels.isEmpty())
			{
				int index=(NEIBlastFurnaceHandler.this.cycleticks/20)%fuels.size();
				if(index<0)index+=fuels.size();
				result.add(fuels.get(index));
			}
			if(slag!=null)result.add(slag);
			return result;
		}
		@Override public List<PositionedStack> getIngredients()
		{return getCycledIngredients(cycleticks/20,Arrays.asList(input));}
		@Override
		public PositionedStack getIngredient()
		{
			return input;
		}
		@Override
		public PositionedStack getResult()
		{
			return output;
		}
	}

	@Override
	public void loadTransferRects()
	{
		transferRects.add(new RecipeTransferRect(new Rectangle(66,21, 32,28), "ieBlastFurnace"));
	}
	@Override
	public void loadCraftingRecipes(String outputId, Object... results)
	{
		if(getOverlayIdentifier().equals(outputId))
		{
			for(BlastFurnaceRecipe r : BlastFurnaceRecipe.recipeList)
				if(displayable(r))
					this.arecipes.add(new CachedBlastFurnaceRecipe(r));
		}
		else
			super.loadCraftingRecipes(outputId, results);
	}
	private static boolean displayable(BlastFurnaceRecipe r)
	{return r!=null && r.time>0 && r.output!=null && r.output.getItem()!=null && r.output.stackSize>0
			&& (r.slag==null || (r.slag.getItem()!=null && r.slag.stackSize>0)) && FluidProducerNEI.input(r.input)!=null;}
	@Override
	public String getRecipeName()
	{
		return StatCollector.translateToLocal("desc.ImmersiveEngineering.name.blastFurnace");
	}
	@Override
	public String getGuiTexture()
	{
		return "immersiveengineering:textures/gui/blastFurnace.png";
	}
	@Override
	public String getOverlayIdentifier()
	{
		return "ieBlastFurnace";
	}
	@Override
	public int recipiesPerPage()
	{
		return 2;
	}
	@Override
	public void loadCraftingRecipes(ItemStack result)
	{
		if(result!=null)
			for(BlastFurnaceRecipe r : BlastFurnaceRecipe.recipeList)
				if(displayable(r) && (Utils.stackMatchesObject(result, r.output) || (r.slag!=null && Utils.stackMatchesObject(result,r.slag))))
					this.arecipes.add(new CachedBlastFurnaceRecipe(r));
	}
	@Override
	public void loadUsageRecipes(ItemStack ingredient)
	{
		if(ingredient==null)return;
		for(BlastFurnaceRecipe r:BlastFurnaceRecipe.recipeList)
			if(displayable(r) && Utils.stackMatchesObject(ingredient,r.input))
			{arecipes.add(new CachedBlastFurnaceRecipe(r));return;}
		if(BlastFurnaceRecipe.isValidBlastFuel(ingredient))
			for(BlastFurnaceRecipe r:BlastFurnaceRecipe.recipeList)
				if(displayable(r))arecipes.add(new CachedBlastFurnaceRecipe(r));
	}

	@Override
	public List<String> handleItemTooltip(GuiRecipe<?> gui, ItemStack stack, List<String> currenttip, int recipe)
	{
		if(stack!=null && BlastFurnaceRecipe.isValidBlastFuel(stack))
			currenttip.add(EnumChatFormatting.GRAY+StatCollector.translateToLocalFormatted("desc.ImmersiveEngineering.info.blastFuelTime", BlastFurnaceRecipe.getBlastFuelTime(stack)));
		return currenttip;
	}
	@Override
	public void drawBackground(int recipe)
	{
		if(arecipes.isEmpty() || recipe<0)return;
		GL11.glColor4f(1, 1, 1, 1);
		changeTexture(getGuiTexture());
		drawTexturedModalRect(-5,0, 0,8, 176, 68);
		CachedBlastFurnaceRecipe r = (CachedBlastFurnaceRecipe) this.arecipes.get(recipe%arecipes.size());
		if(r!=null)
		{
			String s = r.time+" Ticks";
			ClientUtils.font().drawString(s, 120-ClientUtils.font().getStringWidth(s)/2,32, 0xaaaaaa, true);
		}
	}

}