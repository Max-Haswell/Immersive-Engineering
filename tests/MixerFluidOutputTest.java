import blusunrize.immersiveengineering.common.blocks.metal.MixerFluidOutput;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraftforge.fluids.FluidStack;

public class MixerFluidOutputTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static FluidStack f(String name, int amount, String tag) { return new FluidStack(name,amount,tag); }
    public static void main(String[] args) {
        MultiFluidTank tank=new MultiFluidTank(20);
        tank.fill(f("water",8,"a"),true); tank.fill(f("water",5,"b"),true);
        check(MixerFluidOutput.drain(tank,f("water",3,"a"),false,true)==null && tank.getFluidAmount()==13);
        check(MixerFluidOutput.drain(tank,f("water",3,"a"),true,false).amount==3 && tank.getFluidAmount()==13);
        check(MixerFluidOutput.drain(tank,f("water",3,"a"),true,true).amount==3 && tank.getFluidAmount()==10);
        check(MixerFluidOutput.drain(tank,f("water",20,"b"),false,true).amount==5 && tank.getFluidAmount()==5);
        check(MixerFluidOutput.drain(tank,f("water",0,"a"),true,true)==null && tank.getFluidAmount()==5);
        check(MixerFluidOutput.drain(tank,null,true,true)==null);
    }
}
