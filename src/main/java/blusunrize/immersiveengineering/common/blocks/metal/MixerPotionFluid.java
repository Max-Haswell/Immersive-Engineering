package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Server-safe, stack-sensitive display for the mixer's private potion fluid. */
public final class MixerPotionFluid extends Fluid
{
    public MixerPotionFluid(String name) { super(name); }
    private int metadata(FluidStack stack)
    {
        if (stack==null || stack.getFluid()!=this || stack.tag==null || !stack.tag.hasKey("IEPotionMeta",3)) return -1;
        int meta=stack.tag.getInteger("IEPotionMeta");
        return meta>0 && meta<=Short.MAX_VALUE ? meta : -1;
    }
    @Override public String getLocalizedName(FluidStack stack)
    {
        int meta=metadata(stack);
        if (meta<0 || !(Items.potionitem instanceof ItemPotion)) return super.getLocalizedName(stack);
        return StatCollector.translateToLocalFormatted("fluid.immersiveengineering_potion.variant",new ItemStack(Items.potionitem,1,meta).getDisplayName());
    }
    @Override public int getColor(FluidStack stack)
    {
        int meta=metadata(stack);
        if (meta<0 || !(Items.potionitem instanceof ItemPotion)) return super.getColor(stack);
        try
        {
            List<?> effects=((ItemPotion)Items.potionitem).getEffects(meta);
            if (effects==null || effects.isEmpty() || effects.size()>32) return super.getColor(stack);
            List<PotionEffect> safe=new ArrayList<PotionEffect>(effects.size());
            for (Object effect:effects)
            {
                if (!(effect instanceof PotionEffect)) return super.getColor(stack);
                safe.add((PotionEffect)effect);
            }
            return PotionHelper.calcPotionLiquidColor(safe);
        }
        catch (RuntimeException invalid) { return super.getColor(stack); }
    }
}
