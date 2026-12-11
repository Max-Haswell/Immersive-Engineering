package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.gui.GuiMixer;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;

/** Recipe discovery only; long ingredient lists cycle through groups of eight. */
public final class NEIMixerHandler extends TemplateRecipeHandler
{
    private final class CachedMixer extends CachedRecipe
    {
        final MixerRecipe recipe;
        CachedMixer(MixerRecipe recipe){this.recipe=recipe;}
        @Override public List<PositionedStack> getIngredients()
        {
            Object[] all=recipe.getIngredients();
            int pages=Math.max(1,(all.length+7)/8), start=(cycleticks/80%pages)*8;
            List<PositionedStack> result=new ArrayList<PositionedStack>();
            for(int i=start;i<Math.min(start+8,all.length);i++)
            {
                Object value=all[i];
                if(value instanceof String) value=OreDictionary.getOres((String)value);
                if(value instanceof List && ((List<?>)value).isEmpty()) continue;
                result.add(new PositionedStack(value,2+(i-start)%2*21,(i-start)/2*18));
            }
            return getCycledIngredients(cycleticks/20,result);
        }
        @Override public PositionedStack getResult(){return null;}
    }
    private void add(MixerRecipe recipe)
    {
        // An empty ore ingredient has no valid displayed stack; hiding it avoids
        // presenting a recipe that appears to omit an essential ingredient.
        for(Object ingredient:recipe.getIngredients()) if(ingredient instanceof String)
        {
            boolean available=false;
            for(ItemStack option:OreDictionary.getOres((String)ingredient))
                if(option!=null && option.getItem()!=null && option.stackSize>0) { available=true; break; }
            if(!available) return;
        }
        arecipes.add(new CachedMixer(recipe));
    }
    private static FluidStack fluid(String id,Object... values)
    {
        if(values==null || values.length==0) return null;
        if("liquid".equals(id) && values[0] instanceof FluidStack) return (FluidStack)values[0];
        if("item".equals(id) && values[0] instanceof ItemStack)
            return FluidContainerNEILookup.fluid((ItemStack)values[0]);
        return null;
    }
    @Override public void loadCraftingRecipes(String id,Object... values)
    {
        if(getOverlayIdentifier().equals(id)){for(MixerRecipe recipe:MixerRecipe.getRecipes()) add(recipe);return;}
        if("item".equals(id)) { if(values!=null && values.length>0 && values[0] instanceof ItemStack) loadCraftingRecipes((ItemStack)values[0]); return; }
        FluidStack fluid=fluid(id,values);
        if(fluid!=null){for(MixerRecipe recipe:MixerRecipe.getRecipes()) if(recipe.getFluidOutput().isFluidEqual(fluid)) add(recipe);return;}
        super.loadCraftingRecipes(id,values);
    }
    @Override public void loadUsageRecipes(String id,Object... values)
    {
        // A filled container can itself be a recipe ingredient as well as a fluid lookup.
        if("item".equals(id)) { if(values!=null && values.length>0 && values[0] instanceof ItemStack) loadUsageRecipes((ItemStack)values[0]); return; }
        FluidStack fluid=fluid(id,values);
        if(fluid!=null){for(MixerRecipe recipe:MixerRecipe.getRecipes()) if(recipe.getFluidInput().isFluidEqual(fluid)) add(recipe);return;}
        super.loadUsageRecipes(id,values);
    }
    @Override public void loadCraftingRecipes(ItemStack output)
    {
        FluidStack fluid=output==null?null:FluidContainerNEILookup.fluid(output);
        FluidStack potion=MixerPotionNEILookup.fluidForBottle(output);
        for(MixerRecipe recipe:MixerRecipe.getRecipes())
            if((fluid!=null && recipe.getFluidOutput().isFluidEqual(fluid)) || (potion!=null && recipe.getFluidOutput().isFluidEqual(potion))) add(recipe);
    }
    @Override public void loadUsageRecipes(ItemStack input)
    {
        if(input==null) return;
        FluidStack fluid=FluidContainerNEILookup.fluid(input);
        FluidStack potion=MixerPotionNEILookup.fluidForBottle(input);
        for(MixerRecipe recipe:MixerRecipe.getRecipes())
            if(recipe.acceptsIngredient(input) || (fluid!=null && recipe.getFluidInput().isFluidEqual(fluid))
                    || (potion!=null && recipe.getFluidInput().isFluidEqual(potion))) add(recipe);
    }
    @Override public String getRecipeName(){return StatCollector.translateToLocal("ie.manual.entry.mixer.name");}
    @Override public String getGuiTexture(){return "immersiveengineering:textures/gui/mixer.png";}
    @Override public String getOverlayIdentifier(){return "ieMixer";}
    @Override public Class<? extends GuiContainer> getGuiClass(){return GuiMixer.class;}
    @Override public int recipiesPerPage(){return 2;}
    @Override public void loadTransferRects(){transferRects.add(new RecipeTransferRect(new Rectangle(80,20,50,30),getOverlayIdentifier()));}
    @Override public void drawBackground(int index)
    {
        GL11.glColor4f(1,1,1,1);changeTexture(getGuiTexture());drawTexturedModalRect(-5,0,0,8,176,68);
        CachedMixer cached=(CachedMixer)arecipes.get(index); FluidStack in=cached.recipe.getFluidInput(),out=cached.recipe.getFluidOutput();
        ClientUtils.drawRepeatedFluidStackIcon(in,64,13,16,16);
        ClientUtils.drawRepeatedFluidStackIcon(out,133,13,16,16);
        ClientUtils.font().drawString(in.amount+" mB",53,32,0xffffff,true);
        ClientUtils.font().drawString(out.amount+" mB",120,32,0xffffff,true);
        ClientUtils.font().drawString(ClientUtils.font().trimStringToWidth(in.getLocalizedName(),62),49,43,0xffffff,true);
        ClientUtils.font().drawString(ClientUtils.font().trimStringToWidth(out.getLocalizedName(),62),111,53,0xffffff,true);
        ClientUtils.font().drawString(cached.recipe.getEnergy()+" RF",55,57,0xffffff,true);
        int pages=(cached.recipe.getIngredients().length+7)/8;
        if(pages>1) ClientUtils.font().drawString((cycleticks/80%pages+1)+"/"+pages,44,1,0xffffff,true);
    }
}
