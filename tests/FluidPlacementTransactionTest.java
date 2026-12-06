import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacementTransaction;
import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacementTransaction.Result;
public class FluidPlacementTransactionTest {
    static void check(boolean b) { if(!b) throw new AssertionError(); }
    static class Source implements FluidPlacementTransaction.Source {
        int amount=2000; boolean fail,throwsAfter;
        public boolean canReserve(int n) { return amount>=n; }
        public boolean reserve(int n) { if(fail) return false; amount-=n; if(throwsAfter) throw new RuntimeException(); return true; }
    }
    static class Target implements FluidPlacementTransaction.Target {
        int checks; int denyAt; boolean result=true,throwsAfter; int placements;
        FluidPlacementTransaction transaction; Source source;
        public boolean allowed() { return ++checks!=denyAt; }
        public boolean place() {
            placements++;
            if(transaction!=null) check(transaction.place(source,this)==Result.REJECTED);
            if(throwsAfter) throw new RuntimeException(); return result;
        }
    }
    public static void main(String[] args) {
        FluidPlacementTransaction transaction=new FluidPlacementTransaction(); Source s=new Source(); Target t=new Target();
        t.transaction=transaction; t.source=s;
        check(transaction.place(s,t)==Result.PLACED && s.amount==1000 && t.placements==1);
        s=new Source(); t=new Target(); t.denyAt=2;
        check(transaction.place(s,t)==Result.REJECTED && s.amount==2000 && t.placements==0);
        s=new Source(); t=new Target(); t.denyAt=3;
        check(transaction.place(s,t)==Result.UNCERTAIN && s.amount==1000 && t.placements==0);
        s=new Source(); t=new Target(); t.result=false;
        check(transaction.place(s,t)==Result.UNCERTAIN && s.amount==1000);
        s=new Source(); t=new Target(); t.throwsAfter=true;
        check(transaction.place(s,t)==Result.UNCERTAIN && s.amount==1000);
        s=new Source(); t=new Target(); s.throwsAfter=true;
        check(transaction.place(s,t)==Result.UNCERTAIN && s.amount==1000);
        s=new Source(); t=new Target(); s.fail=true;
        check(transaction.place(s,t)==Result.REJECTED && s.amount==2000);
        check(transaction.place(null,t)==Result.REJECTED);
        s=new Source(); t=new Target(); check(transaction.place(s,t)==Result.PLACED); // guard cleared after exceptions
    }
}
