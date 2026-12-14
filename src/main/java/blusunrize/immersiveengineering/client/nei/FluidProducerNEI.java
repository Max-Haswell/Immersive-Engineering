package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Defensive, read-only recipe display helpers for the squeezer and fermenter. */
public final class FluidProducerNEI
{
    private FluidProducerNEI() {}
    public static Object input(Object input)
    {
        if(input instanceof String)input=OreDictionary.getOres((String)input);
        if(input instanceof ItemStack)
        {
            ItemStack stack=(ItemStack)input;
            return valid(stack)?stack.copy():null;
        }
        if(!(input instanceof List))return null;
        ArrayList<ItemStack> choices=new ArrayList<ItemStack>();
        for(Object value:(List<?>)input)
            if(value instanceof ItemStack && valid((ItemStack)value))choices.add(((ItemStack)value).copy());
        return choices.isEmpty()?null:choices;
    }
    private static boolean valid(ItemStack stack)
    { return stack!=null && stack.getItem()!=null && stack.stackSize>0; }
    public static boolean validRecipe(Object input,ItemStack output,FluidStack fluid,int time)
    {
        if(time<=0 || input(input)==null || (output!=null && !valid(output)))return false;
        return fluid==null?output!=null:fluid.amount>0 && fluid.getFluid()!=null;
    }
    public static int level(int ticks,int amount)
    {
        if(amount<=0)return 0;
        if(amount>=12000)return 47;
        int periods=Math.max(1,12000/amount);
        int frame=(ticks/2)%periods;
        if(frame<0)frame+=periods;
        return Math.max(1,Math.min(47,(int)(47*(frame/(float)periods))));
    }
    public static int progress(int ticks,int time)
    {
        if(time<=0)return 0;
        int frame=ticks%time;if(frame<0)frame+=time;
        return (int)(18*(frame/(float)time));
    }
}
