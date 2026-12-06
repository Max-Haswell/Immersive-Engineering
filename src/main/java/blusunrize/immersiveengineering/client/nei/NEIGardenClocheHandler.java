package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.gui.GuiGardenCloche;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.util.Utils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;

/** Discovery only: soil and seed remain in the machine and are not crafting ingredients. */
public final class NEIGardenClocheHandler extends TemplateRecipeHandler
{
    private final class CachedCloche extends CachedRecipe
    {
        private final PositionedStack seed,soil,output;
        private final List<PositionedStack> other=new ArrayList<PositionedStack>();
        CachedCloche(ItemStack seed,ItemStack soil,ItemStack[] outputs)
        {
            this.seed=new PositionedStack(seed,57,26); this.soil=new PositionedStack(soil,57,46);
            output=new PositionedStack(outputs[0],111,26);
            for(int i=1;i<outputs.length;i++) other.add(new PositionedStack(outputs[i],111+(i%2)*18,26+(i/2)*18));
        }
        @Override public List<PositionedStack> getIngredients(){return getCycledIngredients(cycleticks/20,Arrays.asList(seed,soil));}
        @Override public PositionedStack getResult(){return output;}
        @Override public List<PositionedStack> getOtherStacks(){return other;}
    }
    private static final class Entry
    {
        final ItemStack seed,soil; final ItemStack[] outputs;
        Entry(ItemStack seed,ItemStack soil,ItemStack[] outputs){this.seed=seed;this.soil=soil;this.outputs=outputs;}
    }
    private static ItemStack representative(ItemStack stack)
    {
        ItemStack copy=stack.copy();
        if(copy.getItemDamage()==OreDictionary.WILDCARD_VALUE) copy.setItemDamage(0);
        return copy;
    }
    private static List<Entry> recipes()
    {
        List<Entry> entries=new ArrayList<Entry>();
        ItemStack[] seeds={new ItemStack(Items.wheat_seeds),new ItemStack(Items.carrot),new ItemStack(Items.potato),
            new ItemStack(IEContent.itemSeeds),new ItemStack(Items.pumpkin_seeds),new ItemStack(Items.melon_seeds),
            new ItemStack(Items.nether_wart),new ItemStack(Items.reeds),new ItemStack(Blocks.cactus),
            new ItemStack(Blocks.red_mushroom),new ItemStack(Blocks.brown_mushroom)};
        ItemStack[] soils={new ItemStack(Blocks.dirt,1,0),new ItemStack(Blocks.dirt,1,1),new ItemStack(Blocks.dirt,1,2),
            new ItemStack(Blocks.sand,1,0),new ItemStack(Blocks.sand,1,1),new ItemStack(Blocks.soul_sand),new ItemStack(Blocks.mycelium)};
        for(ItemStack seed:seeds) for(ItemStack soil:soils)
        {
            ItemStack[] outputs=TileEntityGardenCloche.builtinHarvest(seed,soil);
            if(outputs!=null) entries.add(new Entry(seed,soil,outputs));
        }
        for(GardenClocheRecipe recipe:GardenClocheRecipe.getRecipes())
        {
            ItemStack seed=representative(recipe.getSeed()),soil=representative(recipe.getSoil());
            // The machine prefers built-ins, then the first registered matching recipe.
            if(TileEntityGardenCloche.builtinHarvest(seed,soil)!=null || GardenClocheRecipe.find(seed,soil)!=recipe) continue;
            entries.add(new Entry(seed,soil,recipe.getOutputs()));
        }
        return entries;
    }
    private void add(Entry entry){arecipes.add(new CachedCloche(entry.seed,entry.soil,entry.outputs));}
    @Override public void loadCraftingRecipes(String id,Object... results)
    {
        if(getOverlayIdentifier().equals(id)){for(Entry entry:recipes()) add(entry);}
        else super.loadCraftingRecipes(id,results);
    }
    @Override public void loadCraftingRecipes(ItemStack result)
    {
        if(result==null) return;
        for(Entry entry:recipes()) for(ItemStack output:entry.outputs)
            if(Utils.stackMatchesObject(result,output)){add(entry);break;}
    }
    @Override public void loadUsageRecipes(ItemStack ingredient)
    {
        if(ingredient==null) return;
        for(Entry entry:recipes())
            if(Utils.stackMatchesObject(ingredient,entry.seed) || Utils.stackMatchesObject(ingredient,entry.soil)) add(entry);
    }
    @Override public String getRecipeName(){return StatCollector.translateToLocal("tile.ImmersiveEngineering.gardenCloche.name");}
    @Override public String getGuiTexture(){return "immersiveengineering:textures/gui/belljar.png";}
    @Override public String getOverlayIdentifier(){return "ieGardenCloche";}
    @Override public Class<? extends GuiContainer> getGuiClass(){return GuiGardenCloche.class;}
    @Override public int recipiesPerPage(){return 2;}
    @Override public void loadTransferRects(){transferRects.add(new RecipeTransferRect(new Rectangle(78,24,24,22),getOverlayIdentifier()));}
    @Override public void drawBackground(int recipe)
    {
        GL11.glColor4f(1,1,1,1);changeTexture(getGuiTexture());drawTexturedModalRect(-5,0,0,8,176,68);
    }
}
