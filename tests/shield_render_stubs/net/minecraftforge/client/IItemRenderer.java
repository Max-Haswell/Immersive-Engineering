package net.minecraftforge.client; import net.minecraft.item.ItemStack;
public interface IItemRenderer { enum ItemRenderType { INVENTORY,ENTITY,EQUIPPED_FIRST_PERSON,EQUIPPED }; enum ItemRendererHelper { EQUIPPED_BLOCK }
 boolean handleRenderType(ItemStack stack,ItemRenderType type); boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper);void renderItem(ItemRenderType type,ItemStack stack,Object... data);
}
