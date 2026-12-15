import blusunrize.immersiveengineering.common.blocks.metal.BottlingContainerFill;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

public class BottlingContainerFillTest {
    static void check(boolean b) { if (!b) throw new AssertionError(); }
    static class Container extends Item implements IFluidContainerItem {
        int simulate=800, actual=600; boolean lie,fail;
        public FluidStack getFluid(ItemStack stack) { return stack.energy==0?null:new FluidStack("concrete",stack.energy,""); }
        public int fill(ItemStack stack, FluidStack fluid, boolean execute) {
            if(fail)throw new RuntimeException();
            if(execute)stack.energy+=lie?actual+1:actual;
            else stack.energy=99; // Simulation receives a detached stack.
            fluid.amount = 0;
            return execute ? actual : simulate;
        }
    }
    public static void main(String[] args) {
        Container item=new Container(); ItemStack source=new ItemStack(item, 1);
        FluidStack fluid=new FluidStack("concrete",1000,"");
        BottlingContainerFill.Result result=BottlingContainerFill.prepare(source,fluid);
        check(result != null && result.amount == 600 && result.stack.energy == 600);
        check(source.energy == 0 && fluid.amount == 1000);
        item.lie=true;check(BottlingContainerFill.prepare(source,fluid)==null);item.lie=false;
        item.fail=true;check(BottlingContainerFill.prepare(source,fluid)==null);item.fail=false;
        ItemStack partlyFilled=new ItemStack(item,1);partlyFilled.energy=100;
        result=BottlingContainerFill.prepare(partlyFilled,fluid);check(result!=null && result.stack.energy==700 && partlyFilled.energy==100);
        final ItemStack live=new ItemStack(new Item(),1);final FluidStack liveFluid=new FluidStack("concrete",1000,"");
        Container hostile=new Container(){public int fill(ItemStack stack,FluidStack value,boolean execute){if(execute)liveFluid.amount=999;return super.fill(stack,value,execute);}};
        ItemStack hostileSource=new ItemStack(hostile,1);
        check(BottlingContainerFill.prepare(hostileSource,liveFluid)==null && hostileSource.energy==0 && liveFluid.amount==999 && live.stackSize==1);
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
