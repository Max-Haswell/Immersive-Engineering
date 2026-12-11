package blusunrize.immersiveengineering.common.util;
import net.minecraft.item.ItemStack;
public class Utils { public static ItemStack copyStackWithAmount(ItemStack stack,int amount){ItemStack copy=stack.copy();copy.stackSize=amount;return copy;} }
