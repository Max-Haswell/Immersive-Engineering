package blusunrize.immersiveengineering.api;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
public class ApiUtils {
    public static Object convertToValidRecipeInput(Object input) { return input instanceof String ? net.minecraftforge.oredict.OreDictionary.getOres((String)input) : input; }
    public static boolean stackMatchesObject(ItemStack stack, Object ingredient) {
        if (ingredient instanceof ItemStack) return stack.getItem() == ((ItemStack)ingredient).getItem() && (((ItemStack)ingredient).getItemDamage()==32767 || stack.getItemDamage()==((ItemStack)ingredient).getItemDamage());
        if (ingredient instanceof ArrayList) for (Object i : (ArrayList<?>)ingredient) if (stackMatchesObject(stack, i)) return true;
        return false;
    }
}
