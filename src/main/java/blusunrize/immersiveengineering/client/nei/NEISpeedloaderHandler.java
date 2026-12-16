package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.crafting.RecipeSpeedloaderLoad;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

/** Displays the dynamic crafting-table recipe with an actually loaded example output. */
public final class NEISpeedloaderHandler extends TemplateRecipeHandler {
    private static boolean ready() { return IEContent.itemRevolver instanceof ItemRevolver && IEContent.itemBullet!=null; }
    private static boolean matches(ItemStack stack,boolean loader) {
        if(stack==null || stack.stackSize<=0)return false;
        return stack.getItem()==(loader?IEContent.itemRevolver:IEContent.itemBullet)
                && (stack.getItemDamage()==(loader?1:2) || stack.getItemDamage()==OreDictionary.WILDCARD_VALUE);
    }
    public class CachedSpeedloader extends CachedRecipe {
        private final List<PositionedStack> ingredients=new ArrayList<PositionedStack>();
        private final PositionedStack result;
        public CachedSpeedloader() {
            ItemStack[] rounds=new ItemStack[8];
            int next=0;
            for(int slot=0;slot<9;slot++) {
                ItemStack stack=slot==4 ? new ItemStack(IEContent.itemRevolver,1,1) : new ItemStack(IEContent.itemBullet,1,2);
                ingredients.add(new PositionedStack(stack,25+slot%3*18,6+slot/3*18));
                if(slot!=4)rounds[next++]=stack.copy();
            }
            ItemStack filled=new ItemStack(IEContent.itemRevolver,1,1);
            ((ItemRevolver)IEContent.itemRevolver).setBullets(filled,rounds);
            result=new PositionedStack(filled,119,24);
        }
        @Override public List<PositionedStack> getIngredients(){return ingredients;}
        @Override public PositionedStack getResult(){return result;}
    }
    @Override public void loadCraftingRecipes(String id,Object... values) {
        if("item".equals(id)) {
            if(values!=null && values.length>0 && values[0] instanceof ItemStack)loadCraftingRecipes((ItemStack)values[0]);
        } else if(getOverlayIdentifier().equals(id)) {
            if(ready())arecipes.add(new CachedSpeedloader());
        } else super.loadCraftingRecipes(id,values);
    }
    @Override public void loadUsageRecipes(String id,Object... values) {
        if("item".equals(id)) {
            if(values!=null && values.length>0 && values[0] instanceof ItemStack)loadUsageRecipes((ItemStack)values[0]);
        } else super.loadUsageRecipes(id,values);
    }
    @Override public void loadCraftingRecipes(ItemStack result) {
        if(ready() && matches(result,true))arecipes.add(new CachedSpeedloader());
    }
    @Override public void loadUsageRecipes(ItemStack input) {
        if(ready() && (matches(input,false) || (matches(input,true) &&
                (input.getItemDamage()==OreDictionary.WILDCARD_VALUE || RecipeSpeedloaderLoad.emptyLoader(input)))))
            arecipes.add(new CachedSpeedloader());
    }
    @Override public String getRecipeName(){return StatCollector.translateToLocal("desc.ImmersiveEngineering.speedloader.nei");}
    @Override public String getGuiTexture(){return "textures/gui/container/crafting_table.png";}
    @Override public String getOverlayIdentifier(){return "ieSpeedloaderLoad";}
    @Override public int recipiesPerPage(){return 2;}
    @Override public void drawBackground(int index){
        GL11.glColor4f(1,1,1,1);changeTexture(getGuiTexture());drawTexturedModalRect(0,0,5,11,166,63);
    }
}
