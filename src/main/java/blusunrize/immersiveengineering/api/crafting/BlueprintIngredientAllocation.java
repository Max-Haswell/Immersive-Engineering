package blusunrize.immersiveengineering.api.crafting;

import java.util.ArrayList;
import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.item.ItemStack;

/** Shared non-mutating allocation for preview and consumption of legacy blueprint inputs. */
public final class BlueprintIngredientAllocation {
    private BlueprintIngredientAllocation() {}
    private static final class Problem {
        int[] unit, available;
        boolean[][] matches;
        int upper;
    }
    private static Problem prepare(Object[] inputs,ItemStack[] slots) {
        if(inputs==null || inputs.length==0 || inputs.length>64 || slots==null || slots.length>64)return null;
        Problem p=new Problem();p.unit=new int[inputs.length];p.available=new int[slots.length];p.matches=new boolean[inputs.length][slots.length];
        long totalAvailable=0,totalRequired=0;
        for(int j=0;j<slots.length;j++) {
            ItemStack slot=slots[j];
            if(slot!=null) {
                if(slot.getItem()==null || slot.stackSize<=0)return null;
                p.available[j]=slot.stackSize;totalAvailable+=slot.stackSize;
            }
        }
        for(int i=0;i<inputs.length;i++) {
            Object in=inputs[i];
            if(in instanceof ItemStack) {
                ItemStack s=(ItemStack)in;if(s.getItem()==null || s.stackSize<=0)return null;p.unit[i]=s.stackSize;
            } else if(in instanceof ArrayList) {
                ArrayList<?> list=(ArrayList<?>)in;if(list.isEmpty())return null;
                for(Object choice:list)if(!(choice instanceof ItemStack) || ((ItemStack)choice).getItem()==null || ((ItemStack)choice).stackSize<=0)return null;
                p.unit[i]=1;
            } else return null;
            totalRequired+=p.unit[i];if(totalRequired>Integer.MAX_VALUE)return null;
            for(int j=0;j<slots.length;j++)if(slots[j]!=null)p.matches[i][j]=ApiUtils.stackMatchesObject(slots[j],in);
        }
        p.upper=(int)Math.min(Integer.MAX_VALUE,totalAvailable/totalRequired);
        return p;
    }
    private static int[] allocate(Problem p,int crafts) {
        if(crafts<=0 || crafts>p.upper)return null;
        int[] required=new int[p.unit.length];long sum=0;
        for(int i=0;i<required.length;i++) {
            long amount=(long)p.unit[i]*crafts;sum+=amount;
            if(amount>Integer.MAX_VALUE || sum>Integer.MAX_VALUE)return null;
            required[i]=(int)amount;
        }
        return MixerIngredientAllocation.allocate(required,p.available,p.matches);
    }
    public static int maxCrafts(Object[] inputs,ItemStack[] slots) {
        Problem p=prepare(inputs,slots);if(p==null)return 0;
        int low=0,high=p.upper;
        while(low<high) {
            int mid=(int)(((long)low+high+1)/2);
            if(allocate(p,mid)!=null)low=mid;else high=mid-1;
        }
        return low;
    }
    /** Returns consumed quantities by slot, or null without changing any inputs. */
    public static int[] plan(Object[] inputs,ItemStack[] slots,int crafts) {
        Problem p=prepare(inputs,slots);return p==null?null:allocate(p,crafts);
    }
}
