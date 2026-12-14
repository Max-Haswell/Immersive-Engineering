package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** NEI must never change the shared ingredient stacks stored in the ore dictionary. */
public final class MetalPressNEIInputs {
    private MetalPressNEIInputs() {}
    public static List<ItemStack> copy(Object input,int amount) {
        ArrayList<ItemStack> result=new ArrayList<ItemStack>();
        if(amount<=0)return result;
        if(input instanceof String)input=OreDictionary.getOres((String)input);
        if(input instanceof ItemStack)append(result,(ItemStack)input,amount);
        else if(input instanceof List)
            for(Object entry:(List<?>)input)if(entry instanceof ItemStack)append(result,(ItemStack)entry,amount);
        return result;
    }
    private static void append(List<ItemStack> result,ItemStack stack,int amount) {
        if(stack==null || stack.getItem()==null || stack.stackSize<=0)return;
        ItemStack clone=stack.copy();clone.stackSize=amount;result.add(clone);
    }
}
