/* Potion cartridge recipe adapted to the 1.7.10 crafting API. */
package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipePotionBullets implements IRecipe {
    public static boolean isBullet(ItemStack stack) {
        return stack!=null && IEContent.itemBullet!=null && stack.getItem()==IEContent.itemBullet
                && stack.getItemDamage()==10 && stack.stackSize>0 && stack.stackSize<=stack.getMaxStackSize();
    }
    public static boolean isPotion(ItemStack stack) {
        return stack!=null && stack.getItem() instanceof ItemPotion && stack.stackSize>0
                && stack.stackSize<=stack.getMaxStackSize() && stack.getItemDamage()>=0
                && stack.getItemDamage()<32767;
    }
    /** Copies both inputs; only one potion is embedded for the one consumed. */
    public static ItemStack create(ItemStack bullet,ItemStack potion) {
        if(!isBullet(bullet) || !isPotion(potion))return null;
        ItemStack result=bullet.copy();result.stackSize=1;
        ItemStack one=potion.copy();one.stackSize=1;
        ItemNBTHelper.setItemStack(result,"potion",one);
        return result;
    }
    private static ItemStack fromGrid(InventoryCrafting grid) {
        if(grid==null || grid.getSizeInventory()>9)return null;
        ItemStack bullet=null,potion=null;
        for(int i=0;i<grid.getSizeInventory();i++) {
            ItemStack stack=grid.getStackInSlot(i);
            if(stack==null)continue;
            if(bullet==null && isBullet(stack))bullet=stack;
            else if(potion==null && isPotion(stack))potion=stack;
            else return null;
        }
        return create(bullet,potion);
    }
    @Override public boolean matches(InventoryCrafting grid,World world) {return fromGrid(grid)!=null;}
    @Override public ItemStack getCraftingResult(InventoryCrafting grid) {return fromGrid(grid);}
    @Override public int getRecipeSize(){return 2;}
    @Override public ItemStack getRecipeOutput(){return IEContent.itemBullet==null?null:new ItemStack(IEContent.itemBullet,1,10);}
}
