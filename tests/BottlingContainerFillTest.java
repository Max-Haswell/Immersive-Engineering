import blusunrize.immersiveengineering.common.blocks.metal.BottlingContainerFill;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

public class BottlingContainerFillTest {
    static void check(boolean b) { if (!b) throw new AssertionError(); }
    static class Container extends Item implements IFluidContainerItem {
        int simulate=800, actual=600;
        public int fill(ItemStack stack, FluidStack fluid, boolean execute) {
            stack.energy = 99; fluid.amount = 0; // Even an invalid simulation cannot mutate the real inputs.
            return execute ? actual : simulate;
        }
    }
    public static void main(String[] args) {
        Container item=new Container(); ItemStack source=new ItemStack(item, 1);
        FluidStack fluid=new FluidStack("concrete",1000,"");
        BottlingContainerFill.Result result=BottlingContainerFill.prepare(source,fluid);
        check(result != null && result.amount == 600 && result.stack.energy == 99);
        check(source.energy == 0 && fluid.amount == 1000);
        item.actual=801; check(BottlingContainerFill.prepare(source,fluid)==null);
        item.actual=0; check(BottlingContainerFill.prepare(source,fluid)==null);
        item.simulate=1001; check(BottlingContainerFill.prepare(source,fluid)==null);
        item.simulate=-1; check(BottlingContainerFill.prepare(source,fluid)==null);
        check(BottlingContainerFill.prepare(new ItemStack(item,2),fluid)==null);
        check(BottlingContainerFill.prepare(new ItemStack(new Item(),1),fluid)==null);
        check(BottlingContainerFill.prepare(source,null)==null);
        check(source.energy==0 && fluid.amount==1000);
    }
}
