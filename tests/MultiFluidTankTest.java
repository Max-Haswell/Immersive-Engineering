import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;

public class MultiFluidTankTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static FluidStack fluid(String name, int amount, String tag) { return new FluidStack(name, amount, tag); }
    public static void main(String[] args) {
        MultiFluidTank tank = new MultiFluidTank(1000);
        check(tank.fill(null, true) == 0 && tank.fill(fluid("water", -1, ""), true) == 0);
        check(tank.fill(fluid("water", 400, ""), false) == 400 && tank.getFluidAmount() == 0);
        check(tank.fill(fluid("water", 400, ""), true) == 400);
        check(tank.fill(fluid("oil", 300, "x"), true) == 300);
        check(tank.fill(fluid("water", 100, ""), true) == 100);
        check(tank.fill(fluid("oil", 500, "y"), true) == 200);
        check(tank.getFluidAmount() == 1000 && tank.getFluids().size() == 3);
        check(tank.getInfo().capacity == 200);
        check(tank.drain(50, false).amount == 50 && tank.getFluidAmount() == 1000);
        tank.getFluid().amount = 0; tank.getFluids().get(0).amount = 0;
        check(tank.getFluidAmount() == 1000 && tank.getFluid().amount == 200);
        check(tank.drain(fluid("oil", 50, "wrong"), true) == null);
        check(tank.drain(fluid("water", 300, ""), true).amount == 300);
        check(tank.drain(500, true).amount == 200);
        check(tank.getFluid().isFluidEqual(fluid("oil", 1, "x")) && tank.getFluidAmount() == 500);
        NBTTagCompound data = tank.writeToNBT(new NBTTagCompound());
        MultiFluidTank restored = new MultiFluidTank(1000); restored.readFromNBT(data);
        check(restored.getFluidAmount() == 500 && restored.getFluids().size() == 2);
        check(restored.drain(1000, true).amount == 300 && restored.drain(1000, true).amount == 200);
        check(restored.getFluid() == null && restored.drain(1, true) == null);
        NBTTagList invalid = new NBTTagList();
        invalid.appendTag(fluid("water", -100, "").writeToNBT(new NBTTagCompound()));
        invalid.appendTag(fluid("water", 2000, "").writeToNBT(new NBTTagCompound()));
        data.setTag("fluids", invalid); restored.readFromNBT(data);
        check(restored.getFluidAmount() == 1000 && restored.getFluids().size() == 1);
        restored.readFromNBT(new NBTTagCompound()); check(restored.getFluidAmount() == 0);
    }
}
