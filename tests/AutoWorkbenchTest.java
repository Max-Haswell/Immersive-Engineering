import java.util.ArrayList;
import java.util.HashSet;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout.Part;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchIngredientPlan;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class AutoWorkbenchTest {
    static void check(boolean b) { if (!b) throw new AssertionError(); }
    public static void main(String[] args) {
        int[] counts=new int[Part.values().length];
        for(int h=-1;h<=0;h++) for(int l=0;l<3;l++) for(int w=-1;w<=1;w++) counts[AutoWorkbenchLayout.part(h,l,w).ordinal()]++;
        check(counts[Part.REDSTONE_ENGINEERING.ordinal()]==1 && counts[Part.LIGHT_ENGINEERING.ordinal()]==4 && counts[Part.HEAVY_ENGINEERING.ordinal()]==2);
        check(counts[Part.SCAFFOLDING.ordinal()]==5 && counts[Part.TREATED_SLAB.ordinal()]==2 && counts[Part.CONVEYOR.ordinal()]==4);
        for (int facing=2;facing<=5;facing++) for (boolean mirror:new boolean[]{false,true}) {
            HashSet<String> cells=new HashSet<String>();
            for(int h=-1;h<=0;h++) for(int l=0;l<3;l++) for(int w=-1;w<=1;w++) {
                int[] p=AutoWorkbenchLayout.offset(h,l,w,facing,mirror); cells.add(p[0]+","+p[1]+","+p[2]);
            }
            check(cells.size()==18);
            check(java.util.Arrays.equals(AutoWorkbenchLayout.partOffset(13,facing,mirror),new int[]{0,0,0}));
            HashSet<String> relative=new HashSet<String>();
            for(int p=0;p<18;p++) { int[] d=AutoWorkbenchLayout.partOffset(p,facing,mirror); relative.add(d[0]+","+d[1]+","+d[2]); }
            check(relative.size()==18);
        }
        Item a=new Item(), b=new Item(); ArrayList<ItemStack> either=new ArrayList<ItemStack>();
        either.add(new ItemStack(a)); either.add(new ItemStack(b));
        ItemStack[] slots={new ItemStack(a),new ItemStack(b)};
        int[] plan=AutoWorkbenchIngredientPlan.plan(new Object[]{either,new ItemStack(a)},slots);
        check(plan!=null && plan[0]==1 && plan[1]==1 && slots[0].stackSize==1);
        check(AutoWorkbenchIngredientPlan.plan(new Object[]{either,new ItemStack(a)},new ItemStack[]{new ItemStack(a)})==null);
        check(AutoWorkbenchIngredientPlan.plan(new Object[]{null},slots)==null);
        ArrayList<Object> bad=new ArrayList<Object>();bad.add(new ItemStack(a));bad.add("invalid");
        check(AutoWorkbenchIngredientPlan.plan(new Object[]{bad},slots)==null);
        bad.clear();bad.add(new ItemStack(a));bad.add(new ItemStack(b,0));
        check(AutoWorkbenchIngredientPlan.plan(new Object[]{bad},slots)==null);

        check(AutoWorkbenchIngredientPlan.plan(new Object[]{new ItemStack(a,2)},slots)==null);
        check(AutoWorkbenchIngredientPlan.plan(new Object[]{new ItemStack(a,2)},new ItemStack[]{new ItemStack(a,1),new ItemStack(a,1)})!=null);
    }
}
