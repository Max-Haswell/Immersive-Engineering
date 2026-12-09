/* Potion spray duration based on Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Only the IE-owned potion fluid, with vanilla potion metadata, has this effect. */
public final class MixerPotionSpray extends ChemthrowerEffect
{
    private final Fluid potion;
    public MixerPotionSpray(Fluid potion) { if(potion==null) throw new IllegalArgumentException(); this.potion=potion; }
    @Override public void applyToEntity(EntityLivingBase target,EntityPlayer shooter,ItemStack thrower,Fluid fluid) { }
    @Override public void applyToBlock(World world,MovingObjectPosition hit,EntityPlayer shooter,ItemStack thrower,Fluid fluid) { }
    @Override public void applyToEntityStack(EntityLivingBase target,EntityPlayer shooter,ItemStack thrower,FluidStack stack)
    {
        if(target==null || stack==null || stack.getFluid()!=potion || stack.tag==null
                || !stack.tag.hasKey("IEPotionMeta",3) || !(Items.potionitem instanceof ItemPotion)) return;
        int meta=stack.tag.getInteger("IEPotionMeta");
        if(meta<=0 || meta>Short.MAX_VALUE) return;
        List<?> effects;
        try { effects=((ItemPotion)Items.potionitem).getEffects(meta); }
        catch(RuntimeException invalid) { return; }
        if(effects==null || effects.size()>32) return;
        for(Object value:effects)
        {
            if(!(value instanceof PotionEffect)) continue;
            PotionEffect e=(PotionEffect)value;
            if(e.getDuration()<=0 || e.getAmplifier()<0 || e.getAmplifier()>255) continue;
            int duration=(int)Math.min(Integer.MAX_VALUE,((long)e.getDuration()+19)/20);
            PotionEffect applied=new PotionEffect(e.getPotionID(),duration,e.getAmplifier());
            applied.setCurativeItems(new ArrayList(e.getCurativeItems()));
            target.addPotionEffect(applied);
        }
    }
}
