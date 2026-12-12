import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockPlacementTransaction;

public final class TwoBlockPlacementTransactionTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static final class Fake implements TwoBlockPlacementTransaction.Operations {
        final TwoBlockPlacementTransaction tx; int cells,foreign,attempts,permitCalls,finishCalls,rollbackCalls;
        int denied=-1,denyAt=-1,mutateAt=-1,failWrite=-1,throwWrite=-1,throwRollback=-1;
        boolean actorValid=true,finish=true,finishMutates,failRollback; String rollbackOrder=""; Runnable hook;
        Fake(TwoBlockPlacementTransaction tx){this.tx=tx;}
        public boolean valid(int mask){return actorValid && foreign==0 && cells==mask;}
        public boolean permitted(int part){permitCalls++;if(hook!=null)hook.run();if(permitCalls==mutateAt)foreign=2;return part!=denied && permitCalls!=denyAt;}
        public boolean place(int part){attempts++;cells|=1<<part;if(part==throwWrite)throw new IllegalStateException();return part!=failWrite;}
        public boolean finish(){finishCalls++;if(finishMutates)foreign=2;return finish;}
        public boolean rollback(int part){rollbackCalls++;rollbackOrder+=part;if(part==throwRollback)throw new IllegalStateException();
            if(failRollback || (foreign&(1<<part))!=0)return false;cells&=~(1<<part);return true;}
    }
    static void expect(TwoBlockPlacementTransaction.Result actual,TwoBlockPlacementTransaction.Result expected){check(actual==expected);}
    public static void main(String[] args) {
        TwoBlockPlacementTransaction tx=new TwoBlockPlacementTransaction();
        Fake ok=new Fake(tx);expect(tx.place(ok),TwoBlockPlacementTransaction.Result.PLACED);check(ok.cells==3 && ok.attempts==2 && ok.finishCalls==1 && ok.rollbackCalls==0);
        for(int part=0;part<2;part++){Fake deny=new Fake(tx);deny.denied=part;expect(tx.place(deny),TwoBlockPlacementTransaction.Result.REJECTED);check(deny.attempts==0);}
        for(int part=0;part<2;part++){Fake fail=new Fake(tx);fail.failWrite=part;expect(tx.place(fail),TwoBlockPlacementTransaction.Result.REJECTED);check(fail.cells==0 && fail.rollbackOrder.equals(part==0?"0":"10"));}
        Fake failFinish=new Fake(tx);failFinish.finish=false;expect(tx.place(failFinish),TwoBlockPlacementTransaction.Result.REJECTED);check(failFinish.cells==0 && failFinish.rollbackOrder.equals("10"));
        Fake mutateBefore=new Fake(tx);mutateBefore.mutateAt=1;expect(tx.place(mutateBefore),TwoBlockPlacementTransaction.Result.REJECTED);check(mutateBefore.attempts==0);
        Fake changedOther=new Fake(tx);changedOther.mutateAt=3;expect(tx.place(changedOther),TwoBlockPlacementTransaction.Result.UNCERTAIN);check(changedOther.cells==0 && changedOther.foreign==2 && changedOther.rollbackOrder.equals("0"));
        Fake changedWritten=new Fake(tx);changedWritten.finishMutates=true;expect(tx.place(changedWritten),TwoBlockPlacementTransaction.Result.UNCERTAIN);check(changedWritten.foreign==2 && changedWritten.rollbackOrder.equals("10"));
        Fake threw=new Fake(tx);threw.throwWrite=1;expect(tx.place(threw),TwoBlockPlacementTransaction.Result.REJECTED);check(threw.cells==0 && threw.rollbackOrder.equals("10"));
        Fake rollbackFail=new Fake(tx);rollbackFail.failWrite=1;rollbackFail.throwRollback=1;expect(tx.place(rollbackFail),TwoBlockPlacementTransaction.Result.UNCERTAIN);check(rollbackFail.rollbackOrder.equals("10"));
        Fake actor=new Fake(tx);actor.hook=new Runnable(){public void run(){actor.actorValid=false;}};expect(tx.place(actor),TwoBlockPlacementTransaction.Result.REJECTED);check(actor.attempts==0);
        Fake recursive=new Fake(tx);final boolean[] called={false};recursive.hook=new Runnable(){public void run(){if(!called[0]){called[0]=true;expect(tx.place(new Fake(tx)),TwoBlockPlacementTransaction.Result.REJECTED);}}};expect(tx.place(recursive),TwoBlockPlacementTransaction.Result.PLACED);check(called[0]);
        expect(tx.place(null),TwoBlockPlacementTransaction.Result.REJECTED);
    }
}
