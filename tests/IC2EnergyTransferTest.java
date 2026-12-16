import blusunrize.immersiveengineering.common.util.compat.IC2EnergyTransfer;

public class IC2EnergyTransferTest {
    static void check(boolean b) { if(!b) throw new AssertionError(); }
    static void close(double a,double b) { check(Math.abs(a-b)<1e-9); }
    static class Sink implements IC2EnergyTransfer.Sink {
        double demand=3, left=0, injected=-1, voltage; int calls; boolean failDemand, failInject;
        public double demand() { if(failDemand) throw new IllegalStateException(); return demand; }
        public double inject(double amount,double v) { calls++; injected=amount; voltage=v; if(failInject) throw new IllegalStateException(); return left; }
    }
    public static void main(String[] args) {
        Sink sink=new Sink();
        close(IC2EnergyTransfer.accepted(sink,5,32,true),3); check(sink.calls==0);
        sink.left=1; close(IC2EnergyTransfer.accepted(sink,5,32,false),2);
        check(sink.calls==1 && sink.injected==3 && sink.voltage==32);
        check(IC2EnergyTransfer.chargedRF(20,4,2)==8);
        sink.left=3; close(IC2EnergyTransfer.accepted(sink,5,32,false),0);
        check(IC2EnergyTransfer.chargedRF(20,4,0)==0);
        sink.left=0; close(IC2EnergyTransfer.accepted(sink,5,32,false),3);
        sink.left=Double.NaN; close(IC2EnergyTransfer.accepted(sink,5,32,false),3);
        sink.left=4; close(IC2EnergyTransfer.accepted(sink,5,32,false),3);
        sink.left=-1; close(IC2EnergyTransfer.accepted(sink,5,32,false),3);
        sink.failInject=true; close(IC2EnergyTransfer.accepted(sink,5,32,false),3); sink.failInject=false;
        sink.failDemand=true; close(IC2EnergyTransfer.accepted(sink,5,32,false),0); sink.failDemand=false;
        sink.demand=Double.NaN; close(IC2EnergyTransfer.accepted(sink,5,32,false),0);
        sink.demand=Double.POSITIVE_INFINITY; close(IC2EnergyTransfer.accepted(sink,5,32,false),0);
        sink.demand=-1; close(IC2EnergyTransfer.accepted(sink,5,32,false),0);
        sink.demand=5; int calls=sink.calls; close(IC2EnergyTransfer.accepted(sink,5,0,false),0); check(calls==sink.calls);
        check(IC2EnergyTransfer.chargedRF(1,4,.01)==1);
        check(IC2EnergyTransfer.chargedRF(10,3,Math.nextUp(1d/3d))==2);
        check(IC2EnergyTransfer.chargedRF(10,3,1d/3d)==1);
        check(IC2EnergyTransfer.chargedRF(1,4,Double.MIN_VALUE)==1);
        check(IC2EnergyTransfer.chargedRF(1,4,0)==0);
        check(IC2EnergyTransfer.chargedRF(100,0,0)==0);
        check(IC2EnergyTransfer.chargedRF(100,4,Double.NaN)==100);
        check(IC2EnergyTransfer.chargedRF(100,4,-1)==100);
        check(IC2EnergyTransfer.chargedRF(100,4,26)==100);
        check(IC2EnergyTransfer.chargedRF(Integer.MAX_VALUE,1,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(IC2EnergyTransfer.receivableRF(100,0,4,.25)==1);
        check(IC2EnergyTransfer.receivableRF(100,0,4,Math.nextDown(.25))==0);
        check(IC2EnergyTransfer.receivableRF(100,99,4,99)==1);
        check(IC2EnergyTransfer.receivableRF(100,0,4,-1)==0);
        check(IC2EnergyTransfer.receivableRF(100,0,4,Double.NaN)==0);
        check(IC2EnergyTransfer.receivableRF(100,0,4,Double.POSITIVE_INFINITY)==0);
        check(IC2EnergyTransfer.receivableRF(100,-1,4,1)==0);
        check(IC2EnergyTransfer.receivableRF(100,101,4,1)==0);
        check(IC2EnergyTransfer.receivableRF(100,0,0,1)==0);
        check(IC2EnergyTransfer.receivableRF(Integer.MAX_VALUE,0,4,Double.MAX_VALUE)==Integer.MAX_VALUE);
        close(IC2EnergyTransfer.demandEU(100,60,4),10);
        close(IC2EnergyTransfer.demandEU(100,-1,4),0);
        close(IC2EnergyTransfer.demandEU(100,0,0),0);
    }
}
