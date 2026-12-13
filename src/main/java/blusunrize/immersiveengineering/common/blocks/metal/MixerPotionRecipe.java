/* 1.7.10 adaptation of IE 1.12.2's MixerPotionHelper. */
package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.Potion;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** A bounded set of vanilla transitions, with 1.7.10 potion metadata in the fluid NBT. */
public final class MixerPotionRecipe
{
    private MixerPotionRecipe() {}
    private static FluidStack potion(Fluid fluid,int meta,int amount)
    {
        NBTTagCompound tag=new NBTTagCompound(); tag.setInteger("IEPotionMeta",meta);
        return new FluidStack(fluid,amount,tag);
    }
    private static int applyRaw(int input,ItemStack ingredient)
    {
        String effect=ingredient.getItem().getPotionEffect(ingredient);
        if (effect==null) return -1;
        int output=PotionHelper.applyIngredient(input,effect);
        return output>0 && output<=Short.MAX_VALUE && output!=input ? output : -1;
    }
    private static int apply(int input,ItemStack ingredient)
    {
        int output=applyRaw(input,ingredient);
        return output>0 && (output&0x4000)==0 ? output : -1;
    }
    /** Splash can have a shorter duration, but not a different effect or amplifier. */
    private static boolean sameSplashEffect(int input,int output)
    {
        List<?> before=((ItemPotion)Items.potionitem).getEffects(input);
        List<?> after=((ItemPotion)Items.potionitem).getEffects(output);
        if (before==null || after==null || before.size()!=1 || after.size()!=1
                || !(before.get(0) instanceof PotionEffect) || !(after.get(0) instanceof PotionEffect)) return false;
        PotionEffect old=(PotionEffect)before.get(0), next=(PotionEffect)after.get(0);
        return old.getPotionID()==next.getPotionID() && old.getAmplifier()==next.getAmplifier();
    }
    private static void bottle(Fluid fluid,int meta)
    {
        BottlingMachineRecipe.addRecipe(new ItemStack(Items.potionitem,1,meta),new ItemStack(Items.glass_bottle),potion(fluid,meta,250));
    }
    /** Accept only genuine upgrades, not metadata-only changes or unrelated effects. */
    private static boolean improves(int base,int result,boolean stronger)
    {
        List<?> before=((ItemPotion)Items.potionitem).getEffects(base);
        List<?> after=((ItemPotion)Items.potionitem).getEffects(result);
        if (before==null || after==null || before.size()!=1 || after.size()!=1
                || !(before.get(0) instanceof PotionEffect) || !(after.get(0) instanceof PotionEffect)) return false;
        PotionEffect old=(PotionEffect)before.get(0), next=(PotionEffect)after.get(0);
        if (old.getPotionID()!=next.getPotionID()) return false;
        return stronger ? next.getAmplifier()>old.getAmplifier()
                : next.getAmplifier()==old.getAmplifier() && next.getDuration()>old.getDuration();
    }
    /** A valid redstone trade-off keeps the effect but exchanges strength for duration. */
    private static boolean weakerAndLonger(int base,int result)
    {
        List<?> before=((ItemPotion)Items.potionitem).getEffects(base);
        List<?> after=((ItemPotion)Items.potionitem).getEffects(result);
        if (before==null || after==null || before.size()!=1 || after.size()!=1
                || !(before.get(0) instanceof PotionEffect) || !(after.get(0) instanceof PotionEffect)) return false;
        PotionEffect old=(PotionEffect)before.get(0), next=(PotionEffect)after.get(0);
        return old.getPotionID()==next.getPotionID() && next.getAmplifier()<old.getAmplifier()
                && next.getDuration()>old.getDuration();
    }
    private static int effectId(int meta)
    {
        List<?> effects=((ItemPotion)Items.potionitem).getEffects(meta);
        return effects!=null && effects.size()==1 && effects.get(0) instanceof PotionEffect
                ? ((PotionEffect)effects.get(0)).getPotionID() : -1;
    }
    private static boolean noEffects(int meta)
    {
        List<?> effects=((ItemPotion)Items.potionitem).getEffects(meta);
        return effects==null || effects.isEmpty();
    }
    private static int corruptedEffect(int id)
    {
        if (id==Potion.moveSpeed.id) return Potion.moveSlowdown.id;
        if (id==Potion.heal.id || id==Potion.poison.id || id==Potion.waterBreathing.id) return Potion.harm.id;
        if (id==Potion.regeneration.id || id==Potion.damageBoost.id) return Potion.weakness.id;
        if (id==Potion.nightVision.id) return Potion.invisibility.id;
        return -1;
    }
    private static void upgrades(Fluid fluid,int result,Set<Integer> bottled,Set<Integer> candidates,Set<Integer> glowstoneSources,Set<Integer> upgradedSources)
    {
        boolean first=upgradedSources.add(result);
        ItemStack[] modifiers={new ItemStack(Items.redstone),new ItemStack(Items.glowstone_dust)};
        for (int i=0;i<modifiers.length;i++)
        {
            boolean splash=(result&0x4000)!=0;
            int upgraded=splash ? applyRaw(result,modifiers[i]) : apply(result,modifiers[i]);
            if (upgraded<0 || ((upgraded&0x4000)!=0)!=splash || !improves(result,upgraded,i==1)) continue;
            if (first)
            {
                MixerRecipe.addRecipe(potion(fluid,upgraded,1000),potion(fluid,result,1000),new Object[]{modifiers[i]},6400);
                if (bottled.add(upgraded)) bottle(fluid,upgraded);
            }
            if (i==1) glowstoneSources.add(result);
            if (candidates!=null) candidates.add(upgraded);
        }
    }
    public static boolean register(Fluid fluid)
    {
        if (fluid==null || FluidRegistry.WATER==null || !(Items.potionitem instanceof ItemPotion)) return false;
        ItemStack wart=new ItemStack(Items.nether_wart);
        int awkward=apply(0,wart);
        if (awkward<0) return false;
        MixerRecipe.addRecipe(potion(fluid,awkward,1000),new FluidStack(FluidRegistry.WATER,1000),new Object[]{wart},6400);
        bottle(fluid,awkward);
        Set<Integer> bottled=new LinkedHashSet<Integer>(); bottled.add(awkward);
        Set<Integer> candidates=new LinkedHashSet<Integer>();
        Set<Integer> glowstoneSources=new LinkedHashSet<Integer>();
        Set<Integer> upgradedSources=new LinkedHashSet<Integer>();
        ItemStack[] ingredients={new ItemStack(Items.sugar),new ItemStack(Items.magma_cream),
            new ItemStack(Items.speckled_melon),new ItemStack(Items.spider_eye),new ItemStack(Items.ghast_tear),
            new ItemStack(Items.blaze_powder),new ItemStack(Items.golden_carrot),new ItemStack(Items.fish,1,3)};
        for (ItemStack ingredient:ingredients)
        {
            int result=apply(awkward,ingredient);
            if (result<0) continue;
            List<?> effects=((ItemPotion)Items.potionitem).getEffects(result);
            if (effects==null || effects.isEmpty()) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,awkward,1000),new Object[]{ingredient},6400);
            if (bottled.add(result)) bottle(fluid,result);
            candidates.add(result);
            upgrades(fluid,result,bottled,candidates,glowstoneSources,upgradedSources);
        }
        ItemStack fermented=new ItemStack(Items.fermented_spider_eye);
        int weakness=apply(0,fermented);
        if (weakness>0 && effectId(weakness)==Potion.weakness.id)
        {
            MixerRecipe.addRecipe(potion(fluid,weakness,1000),new FluidStack(FluidRegistry.WATER,1000),new Object[]{fermented},6400);
            if (bottled.add(weakness)) bottle(fluid,weakness);
            upgrades(fluid,weakness,bottled,null,glowstoneSources,upgradedSources);
        }
        // In 1.7.10, awkward potion can also be corrupted into weakness.
        int awkwardWeakness=apply(awkward,fermented);
        if (awkwardWeakness>0 && effectId(awkwardWeakness)==Potion.weakness.id)
        {
            MixerRecipe.addRecipe(potion(fluid,awkwardWeakness,1000),potion(fluid,awkward,1000),new Object[]{fermented},6400);
            if (bottled.add(awkwardWeakness))
            {
                bottle(fluid,awkwardWeakness);
                upgrades(fluid,awkwardWeakness,bottled,null,glowstoneSources,upgradedSources);
            }
        }
        // The legacy brewing system has several effectless intermediate potions.
        // Exact metadata checks avoid treating an unrelated modded potion as a base.
        Set<Integer> basePotions=new LinkedHashSet<Integer>();
        ItemStack[] bases={new ItemStack(Items.sugar),new ItemStack(Items.magma_cream),
            new ItemStack(Items.speckled_melon),new ItemStack(Items.spider_eye),new ItemStack(Items.ghast_tear),
            new ItemStack(Items.blaze_powder),new ItemStack(Items.redstone),new ItemStack(Items.glowstone_dust)};
        for (int i=0;i<bases.length;i++)
        {
            int expected=i<6 ? 8192 : (i==6 ? 64 : 32);
            int base=apply(0,bases[i]);
            if (base!=expected || !noEffects(0) || !noEffects(base)) continue;
            MixerRecipe.addRecipe(potion(fluid,base,1000),new FluidStack(FluidRegistry.WATER,1000),new Object[]{bases[i]},6400);
            basePotions.add(base);
            if (bottled.add(base)) bottle(fluid,base);
        }
        // This is the 1.7.10 splash mundane potion, not a 1.9 splash water bottle.
        ItemStack gunpowder=new ItemStack(Items.gunpowder);
        if (basePotions.contains(8192) && applyRaw(8192,gunpowder)==16384 && noEffects(16384))
        {
            MixerRecipe.addRecipe(potion(fluid,16384,1000),potion(fluid,8192,1000),new Object[]{gunpowder},6400);
            basePotions.add(16384);
            if (bottled.add(16384)) bottle(fluid,16384);
        }
        for (int base:basePotions)
        {
            boolean splash=(base&0x4000)!=0;
            int result=splash ? applyRaw(base,fermented) : apply(base,fermented);
            if (result<0 || ((result&0x4000)!=0)!=splash || effectId(result)!=Potion.weakness.id) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,base,1000),new Object[]{fermented},6400);
            if (bottled.add(result))
            {
                bottle(fluid,result);
                upgrades(fluid,result,bottled,null,glowstoneSources,upgradedSources);
            }
        }
        // Legacy brewing accepts changes from effectless potions even if the result
        // also has no effects. Explore only the vanilla base flags (at most 32
        // metadata combinations), never arbitrary modded effects or extra NBT.
        Set<Integer> intermediates=new LinkedHashSet<Integer>(basePotions);
        if(noEffects(awkward)) intermediates.add(awkward);
        ArrayList<Integer> pendingBases=new ArrayList<Integer>(intermediates);
        ItemStack[] baseModifiers={wart,new ItemStack(Items.redstone),new ItemStack(Items.glowstone_dust),gunpowder};
        final int allowedBaseBits=16|32|64|8192|16384;
        for(int cursor=0;cursor<pendingBases.size();cursor++)
        {
            int source=pendingBases.get(cursor);
            if((source & ~allowedBaseBits)!=0 || !noEffects(source)) continue;
            for(ItemStack modifier:baseModifiers)
            {
                int result=applyRaw(source,modifier);
                if(result<0 || (result & ~allowedBaseBits)!=0 || !noEffects(result)) continue;
                boolean splashBefore=(source&0x4000)!=0, splashAfter=(result&0x4000)!=0;
                if(splashBefore && !splashAfter) continue;
                // Mundane -> splash was already registered above.
                if(source==8192 && result==16384 && modifier.getItem()==Items.gunpowder) continue;
                MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{modifier},6400);
                if(bottled.add(result)) bottle(fluid,result);
                if(intermediates.add(result)) pendingBases.add(result);
            }
        }
        // Pre-modified awkward potions can turn into an already-known vanilla
        // effect, retaining strength/duration flags. Avoid creating unverified
        // effects or new arbitrary metadata for this path.
        for(int source:intermediates)
        {
            if(source==awkward) continue; // already registered above
            boolean splash=(source&0x4000)!=0;
            for(ItemStack ingredient:ingredients)
            {
                int result=applyRaw(source,ingredient);
                if(result<0 || ((result&0x4000)!=0)!=splash || !bottled.contains(result) || effectId(result)<0) continue;
                MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{ingredient},6400);
            }
        }
        Set<Integer> corrupted=new LinkedHashSet<Integer>();
        for (int source:candidates)
        {
            int expected=corruptedEffect(effectId(source));
            if (expected<0) continue;
            int result=apply(source,fermented);
            if (result<0 || effectId(result)!=expected) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{fermented},6400);
            if (bottled.add(result)) bottle(fluid,result);
            corrupted.add(result);
        }
        for (int result:corrupted) upgrades(fluid,result,bottled,null,glowstoneSources,upgradedSources);
        // 1.7.10 represents thrown potions in metadata, unlike the 1.12 item model.
        ItemStack powder=new ItemStack(Items.gunpowder);
        for (int source:new ArrayList<Integer>(bottled))
        {
            if ((source&0x4000)!=0) continue;
            int splash=applyRaw(source,powder);
            if (splash<0 || (splash&0x4000)==0 || !sameSplashEffect(source,splash)) continue;
            MixerRecipe.addRecipe(potion(fluid,splash,1000),potion(fluid,source,1000),new Object[]{powder},6400);
            if (bottled.add(splash)) bottle(fluid,splash);
        }
        // Vanilla may also apply modifiers after a potion has become splash.
        // Only register transformations whose splash flag and effects survive validation.
        for (int source:new ArrayList<Integer>(bottled))
        {
            if ((source&0x4000)==0 || effectId(source)<0) continue;
            upgrades(fluid,source,bottled,null,glowstoneSources,upgradedSources);
            int expected=corruptedEffect(effectId(source));
            if (expected<0) continue;
            int result=applyRaw(source,fermented);
            if (result<0 || (result&0x4000)==0 || effectId(result)!=expected) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{fermented},6400);
            if (bottled.add(result)) bottle(fluid,result);
        }
        // Redstone can trade an existing level II effect for an extended level I.
        // The target must already be a known bottled variant, not arbitrary metadata.
        ItemStack redstone=new ItemStack(Items.redstone);
        for (int source:new ArrayList<Integer>(bottled))
        {
            boolean splash=(source&0x4000)!=0;
            int result=splash ? applyRaw(source,redstone) : apply(source,redstone);
            if (result<0 || ((result&0x4000)!=0)!=splash || !bottled.contains(result)
                    || !weakerAndLonger(source,result)) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{redstone},6400);
        }
        // Glowstone trades the extra duration for a known stronger variant.
        // Splash upgrades may already have registered this source; do not duplicate it.
        ItemStack glowstone=new ItemStack(Items.glowstone_dust);
        for (int source:new ArrayList<Integer>(bottled))
        {
            if (glowstoneSources.contains(source)) continue;
            boolean splash=(source&0x4000)!=0;
            int result=splash ? applyRaw(source,glowstone) : apply(source,glowstone);
            if (result<0 || ((result&0x4000)!=0)!=splash || !bottled.contains(result)
                    || !weakerAndLonger(result,source)) continue;
            MixerRecipe.addRecipe(potion(fluid,result,1000),potion(fluid,source,1000),new Object[]{glowstone},6400);
            glowstoneSources.add(source);
        }
        return true;
    }
}
