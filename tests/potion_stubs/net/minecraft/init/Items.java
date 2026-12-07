package net.minecraft.init;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
public class Items {
 private static Item reagent(final String effect){return new Item(){public String getPotionEffect(ItemStack s){return effect;}};}
 public static Item nether_wart=reagent("wart"),sugar=reagent("sugar"),magma_cream=reagent("magma"),speckled_melon=reagent("melon"),spider_eye=reagent("spider"),ghast_tear=reagent("ghast"),blaze_powder=reagent("blaze"),golden_carrot=reagent("carrot"),fish=reagent("fish");
 public static Item gunpowder=reagent("gunpowder"),fermented_spider_eye=reagent("fermented"),redstone=reagent("redstone"),glowstone_dust=reagent("glowstone");
 public static Item potionitem=new ItemPotion(), glass_bottle=new Item();
}
