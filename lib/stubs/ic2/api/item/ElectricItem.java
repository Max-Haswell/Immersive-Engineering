package ic2.api.item;

import net.minecraft.item.ItemStack;

/**
 * Compile-time stub of IC2's ElectricItem helper.
 * At runtime the real IC2 provides this class.
 */
public class ElectricItem
{
    public static IElectricItemManager manager;

    public interface IElectricItemManager
    {
        double getCharge(ItemStack stack);

        double discharge(ItemStack item, double dischargeAmount, int tier, boolean useExtraCharge, boolean ignoreCharge, boolean simulate);

        double charge(ItemStack item, double amount, int tier, boolean doTransfer, boolean simulate);
    }
}
