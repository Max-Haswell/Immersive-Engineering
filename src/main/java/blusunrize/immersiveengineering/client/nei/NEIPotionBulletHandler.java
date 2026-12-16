package blusunrize.immersiveengineering.client.nei;

import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.crafting.RecipePotionBullets;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

/** Dynamic example, not a transfer handler: preserves the queried potion and cartridge NBT. */
public final class NEIPotionBulletHandler extends TemplateRecipeHandler {
    private static ItemStack bullet() {return IEContent.itemBullet==null?null:new ItemStack(IEContent.itemBullet,1,10);}
    private static ItemStack potion() {return new ItemStack(Items.potionitem,1,0);}
    private static ItemStack one(ItemStack stack) {ItemStack copy=stack.copy();copy.stackSize=1;return copy;}
    private void add(ItemStack cartridge,ItemStack liquid) {
        ItemStack result=RecipePotionBullets.create(cartridge,liquid);
        if(result!=null)arecipes.add(new CachedPotionBullet(one(cartridge),one(liquid),result));
    }
    public class CachedPotionBullet extends CachedRecipe {
        private final List<PositionedStack> ingredients=new ArrayList<PositionedStack>();
        private final PositionedStack result;
        CachedPotionBullet(ItemStack bullet,ItemStack potion,ItemStack output) {
            ingredients.add(new PositionedStack(bullet,25,6));ingredients.add(new PositionedStack(potion,43,6));
            result=new PositionedStack(output,119,24);
        }
        @Override public List<PositionedStack> getIngredients(){return ingredients;}
        @Override public PositionedStack getResult(){return result;}
    }
    @Override public void loadCraftingRecipes(String id,Object... values) {
        if("item".equals(id)) {
            if(values!=null && values.length>0 && values[0] instanceof ItemStack)loadCraftingRecipes((ItemStack)values[0]);
        } else if(getOverlayIdentifier().equals(id)) add(bullet(),potion());
        else super.loadCraftingRecipes(id,values);
    }
    @Override public void loadUsageRecipes(String id,Object... values) {
        if("item".equals(id)) {
            if(values!=null && values.length>0 && values[0] instanceof ItemStack)loadUsageRecipes((ItemStack)values[0]);
        } else super.loadUsageRecipes(id,values);
    }
    @Override public void loadCraftingRecipes(ItemStack result) {
        if(result==null || result.stackSize<=0 || result.getItem()!=IEContent.itemBullet
                || (result.getItemDamage()!=10 && result.getItemDamage()!=OreDictionary.WILDCARD_VALUE))return;
        ItemStack input=result.getItemDamage()==OreDictionary.WILDCARD_VALUE?bullet():one(result);
        ItemStack liquid=potion();
        if(result.hasTagCompound() && ItemNBTHelper.hasKey(result,"potion")) {
            try { liquid=ItemNBTHelper.getItemStack(result,"potion"); }
            catch(RuntimeException invalid) { return; }
            if(!RecipePotionBullets.isPotion(liquid))return;
        }
        add(input,liquid);
    }
    @Override public void loadUsageRecipes(ItemStack input) {
        if(input==null || input.stackSize<=0)return;
        if(RecipePotionBullets.isBullet(input))add(one(input),potion());
        else if(input.getItem()==IEContent.itemBullet && input.getItemDamage()==OreDictionary.WILDCARD_VALUE)add(bullet(),potion());
        else if(RecipePotionBullets.isPotion(input))add(bullet(),one(input));
    }
    @Override public String getRecipeName(){return StatCollector.translateToLocal("desc.ImmersiveEngineering.potionBullet.nei");}
    @Override public String getGuiTexture(){return "textures/gui/container/crafting_table.png";}
    @Override public String getOverlayIdentifier(){return "iePotionBullet";}
    @Override public int recipiesPerPage(){return 2;}
    @Override public void drawBackground(int index){
        GL11.glColor4f(1,1,1,1);changeTexture(getGuiTexture());drawTexturedModalRect(0,0,5,11,166,63);
    }
}
