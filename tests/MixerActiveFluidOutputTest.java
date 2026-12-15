import blusunrize.immersiveengineering.common.blocks.metal.MixerActiveFluidOutput;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraftforge.fluids.FluidStack;

public class MixerActiveFluidOutputTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    static class Receiver implements MixerActiveFluidOutput.Receiver {
        int received, calls; boolean secondOnly, shortCommit;
        public int fill(FluidStack s, boolean execute) {
            if (secondOnly && s.isFluidEqual(new FluidStack("a",1,""))) return 0;
            int n=Math.min(s.amount,shortCommit && execute ? 10 : 100);
            if(execute) { received+=n; calls++; }
            return n;
        }
    }
    public static void main(String[] args) {
        MultiFluidTank tank = new MultiFluidTank(8000);
        tank.fill(new FluidStack("a",50,""),true); tank.fill(new FluidStack("b",100,""),true);
        Receiver r=new Receiver();
        check(MixerActiveFluidOutput.transfer(tank,r,80)==80 && r.received==80 && r.calls==2 && tank.getFluidAmount()==70);
        check(MixerActiveFluidOutput.transfer(tank,r,0)==0 && tank.getFluidAmount()==70);
        tank.fill(new FluidStack("a",20,""),true); r.secondOnly=true; r.shortCommit=true;
        check(MixerActiveFluidOutput.transfer(tank,r,80)==10 && tank.getFluidAmount()==80);
        check(tank.drain(new FluidStack("a",99,""),false).amount==20);
        check(tank.drain(new FluidStack("b",99,""),false).amount==60);
        // Top-only output never offers or drains the lower layer, even if the top is rejected.
        MultiFluidTank topTank=new MultiFluidTank(100);topTank.fill(new FluidStack("a",30,""),true);topTank.fill(new FluidStack("b",20,""),true);
        final String[] last={null}; MixerActiveFluidOutput.Receiver topReceiver=new MixerActiveFluidOutput.Receiver(){
            public int fill(FluidStack s,boolean execute){last[0]=s.isFluidEqual(new FluidStack("b",1,""))?"b":"a";return s.amount;}};
        check(MixerActiveFluidOutput.transfer(topTank,topReceiver,80,false)==20 && "b".equals(last[0]) && topTank.getFluidAmount()==30);
        topTank.fill(new FluidStack("b",20,""),true);
        MixerActiveFluidOutput.Receiver rejectTop=new MixerActiveFluidOutput.Receiver(){public int fill(FluidStack s,boolean execute){check(s.isFluidEqual(new FluidStack("b",1,"")));return 0;}};
        check(MixerActiveFluidOutput.transfer(topTank,rejectTop,80,false)==0 && topTank.getFluidAmount()==50);
        // A simulation can replace the receiver, revoke access or mutate a layer.
        final MultiFluidTank guardedTank=new MultiFluidTank(100);guardedTank.fill(new FluidStack("a",30,""),true);
        final boolean[] valid={true};final int[] commits={0};
        MixerActiveFluidOutput.GuardedReceiver revoke=new MixerActiveFluidOutput.GuardedReceiver(){
            public boolean valid(){return valid[0];}
            public int fill(FluidStack f,boolean execute){if(!execute)valid[0]=false;else commits[0]++;return f.amount;}
        };
        check(MixerActiveFluidOutput.transfer(guardedTank,revoke,20)==0 && commits[0]==0 && guardedTank.getFluidAmount()==30);
        MixerActiveFluidOutput.GuardedReceiver mutate=new MixerActiveFluidOutput.GuardedReceiver(){
            public boolean valid(){return true;}
            public int fill(FluidStack f,boolean execute){if(!execute)guardedTank.fill(new FluidStack("b",5,""),true);else commits[0]++;return f.amount;}
        };
        check(MixerActiveFluidOutput.transfer(guardedTank,mutate,20)==0 && commits[0]==0 && guardedTank.getFluidAmount()==35);
        final MultiFluidTank guardMutation=new MultiFluidTank(100);guardMutation.fill(new FluidStack("a",20,""),true);
        MixerActiveFluidOutput.GuardedReceiver mutateGuard=new MixerActiveFluidOutput.GuardedReceiver(){
            public boolean valid(){guardMutation.drain(new FluidStack("a",1,""),true);return true;}
            public int fill(FluidStack f,boolean execute){if(execute)commits[0]++;return f.amount;}
        };
        check(MixerActiveFluidOutput.transfer(guardMutation,mutateGuard,20)==0 && guardMutation.getFluidAmount()==19 && commits[0]==0);
        final MultiFluidTank mutationOnCommit=new MultiFluidTank(100);mutationOnCommit.fill(new FluidStack("a",30,""),true);
        MixerActiveFluidOutput.Receiver callback=new MixerActiveFluidOutput.Receiver(){public int fill(FluidStack f,boolean execute){if(execute){mutationOnCommit.fill(new FluidStack("b",5,""),true);return 0;}return f.amount;}};
        check(MixerActiveFluidOutput.transfer(mutationOnCommit,callback,20)==0 && mutationOnCommit.getFluidAmount()==15);
        // A rejected first layer can revoke access: do not even simulate the next one.
        final MultiFluidTank revokeNext=new MultiFluidTank(100);revokeNext.fill(new FluidStack("a",20,""),true);revokeNext.fill(new FluidStack("b",20,""),true);
        final boolean[] permission={true};final int[] attempts={0};
        MixerActiveFluidOutput.GuardedReceiver rejected=new MixerActiveFluidOutput.GuardedReceiver(){
            public boolean valid(){return permission[0];}
            public int fill(FluidStack f,boolean execute){attempts[0]++;permission[0]=false;return 0;}
        };
        check(MixerActiveFluidOutput.transfer(revokeNext,rejected,40)==0 && attempts[0]==1 && revokeNext.getFluidAmount()==40);
        // Out-of-range simulations cannot justify debiting a layer or trying another.
        final MultiFluidTank invalidSimulationTank=new MultiFluidTank(100);invalidSimulationTank.fill(new FluidStack("a",20,""),true);invalidSimulationTank.fill(new FluidStack("b",20,""),true);
        final int[] simulations={0},badExecutions={0};
        MixerActiveFluidOutput.Receiver overReport=new MixerActiveFluidOutput.Receiver(){public int fill(FluidStack f,boolean execute){if(execute)badExecutions[0]++;else simulations[0]++;return f.amount+1;}};
        check(MixerActiveFluidOutput.transfer(invalidSimulationTank,overReport,40)==0 && invalidSimulationTank.getFluidAmount()==40 && simulations[0]==1 && badExecutions[0]==0);
        simulations[0]=0;
        MixerActiveFluidOutput.Receiver underReport=new MixerActiveFluidOutput.Receiver(){public int fill(FluidStack f,boolean execute){if(execute)badExecutions[0]++;else simulations[0]++;return -1;}};
        check(MixerActiveFluidOutput.transfer(invalidSimulationTank,underReport,40)==0 && invalidSimulationTank.getFluidAmount()==40 && simulations[0]==1 && badExecutions[0]==0);
        // A malformed negative result may follow a real insert; never refund it.
        final MultiFluidTank invalidTank=new MultiFluidTank(100);invalidTank.fill(new FluidStack("a",20,""),true);invalidTank.fill(new FluidStack("b",20,""),true);
        final int[] invalidCommits={0};
        MixerActiveFluidOutput.Receiver invalidReport=new MixerActiveFluidOutput.Receiver(){public int fill(FluidStack f,boolean execute){if(execute){invalidCommits[0]++;return -1;}return f.amount;}};
        check(MixerActiveFluidOutput.transfer(invalidTank,invalidReport,40)==20 && invalidTank.getFluidAmount()==20 && invalidCommits[0]==1);
        check(invalidTank.getFluid().isFluidEqual(new FluidStack("b",1,"")));
        MultiFluidTank ordered=new MultiFluidTank(100);
        ordered.fill(new FluidStack("a",10,""),true); ordered.fill(new FluidStack("b",10,""),true);
        MixerActiveFluidOutput.Receiver rejectCommit=new MixerActiveFluidOutput.Receiver() {
            public int fill(FluidStack s, boolean execute) { return execute ? 0 : s.amount; }
        };
        check(MixerActiveFluidOutput.transfer(ordered,rejectCommit,80)==0);
        check(ordered.getFluid().isFluidEqual(new FluidStack("b",1,"")) && ordered.getFluidAmount()==20);
        MixerActiveFluidOutput.Receiver throwsAfterCommit=new MixerActiveFluidOutput.Receiver() {
            public int fill(FluidStack s, boolean execute) { if(execute) throw new IllegalStateException(); return s.amount; }
        };
        try { MixerActiveFluidOutput.transfer(ordered,throwsAfterCommit,80); throw new AssertionError(); }
        catch (IllegalStateException expected) { }
        check(ordered.getFluidAmount()==10); // uncertain transfer is not refunded
    }
}
