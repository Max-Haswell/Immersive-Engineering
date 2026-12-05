package blusunrize.immersiveengineering.api;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
public class ApiUtils {
    public static boolean stackMatchesObject(ItemStack stack, Object ingredient) {
        if (ingredient instanceof ItemStack) return stack.getItem() == ((ItemStack)ingredient).getItem();
        if (ingredient instanceof ArrayList) for (Object i : (ArrayList<?>)ingredient) if (stackMatchesObject(stack, i)) return true;
        return false;
    }
}
