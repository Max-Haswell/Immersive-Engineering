package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.Fluid;import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
public class MixerManualPotionTransfer { public interface Context {boolean allowed();int selectedSlot();ItemStack held();void replace(int i,ItemStack s);void changed();}public boolean isActive(){return false;}public boolean transfer(MultiFluidTank t,Fluid f,Context c){return false;}public boolean fillBottle(MultiFluidTank t,Fluid f,Context c){return false;} }
