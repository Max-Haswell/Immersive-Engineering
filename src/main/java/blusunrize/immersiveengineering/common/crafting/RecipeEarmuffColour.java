/* Earmuff dyeing adapted from Immersive Engineering 1.12.2. */
package blusunrize.immersiveengineering.common.crafting;

import java.util.ArrayList;
import blusunrize.immersiveengineering.common.items.EarmuffColour;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public final class RecipeEarmuffColour implements IRecipe {
    private static ItemStack create(InventoryCrafting inventory) {
        if(inventory==null || ItemEarmuffs.instance==null || inventory.getSizeInventory()>9)return null;
        ItemStack earmuff=null;
        ArrayList<Integer> colours=new ArrayList<Integer>();
        for(int i=0;i<inventory.getSizeInventory();i++) {
            ItemStack stack=inventory.getStackInSlot(i);
            if(stack==null)continue;
            if(stack.getItem()==null || stack.stackSize<=0 || stack.stackSize>stack.getMaxStackSize())return null;
            if(stack.getItem()==ItemEarmuffs.instance) {
                if(earmuff!=null || stack.stackSize!=1)return null;
                earmuff=stack;
            } else {
                int dye=Utils.getDye(stack);
                if(dye<0 || dye>=16 || colours.size()>=8)return null;
                // 1.7.10 uses wool order for fleece and reversed dye metadata.
                float[] rgb=EntitySheep.fleeceColorTable[15-dye];
                int r=(int)(rgb[0]*255),g=(int)(rgb[1]*255),b=(int)(rgb[2]*255);
                colours.add((r<<16)|(g<<8)|b);
            }
        }
        if(earmuff==null || colours.isEmpty())return null;
        int[] dyes=new int[colours.size()];for(int i=0;i<dyes.length;i++)dyes[i]=colours.get(i);
        ItemStack result=earmuff.copy();
        EarmuffColour.set(result,EarmuffColour.mix(EarmuffColour.get(earmuff),dyes));
        return result;
    }
    @Override public boolean matches(InventoryCrafting inventory,World world) {return create(inventory)!=null;}
    @Override public ItemStack getCraftingResult(InventoryCrafting inventory) {return create(inventory);}
    @Override public int getRecipeSize(){return 9;}
    @Override public ItemStack getRecipeOutput(){return null;}
}
