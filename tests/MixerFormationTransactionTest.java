import java.util.Arrays;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerFormationTransaction;

public class MixerFormationTransactionTest {
    static class Mock implements MixerFormationTransaction.Operations {
        int[] cells = {1,1,1,1};
        boolean prepared = true, finished;
        int fail = -1, throwAt = -1, restoreFailure = -1, restores;
        public int size() { return cells.length; }
        public boolean prepare() { return prepared; }
        public boolean replace(int i) {
            cells[i] = 2;
            if (throwAt == i) throw new IllegalStateException("replace");
            return fail != i;
        }
        public void restore(int i) { restores++; cells[i] = 1; if (i == restoreFailure) throw new IllegalStateException("restore"); }
        public void finish() { finished = true; }
    }
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Mock ok = new Mock(); check(MixerFormationTransaction.run(ok));
        check(ok.finished && Arrays.equals(ok.cells, new int[]{2,2,2,2}));
        Mock denied = new Mock(); denied.prepared = false;
        check(!MixerFormationTransaction.run(denied) && denied.restores == 0);
        for (int fail = 0; fail < 4; fail++) {
            Mock m = new Mock(); m.fail = fail;
            check(!MixerFormationTransaction.run(m));
            check(Arrays.equals(m.cells, new int[]{1,1,1,1}) && m.restores == fail+1 && !m.finished);
        }
        Mock throwing = new Mock(); throwing.throwAt = 2; throwing.restoreFailure = 1;
        try { MixerFormationTransaction.run(throwing); throw new AssertionError(); }
        catch (IllegalStateException expected) { check(expected.getSuppressed().length == 1); }
        check(Arrays.equals(throwing.cells, new int[]{1,1,1,1}) && throwing.restores == 3);
        Mock brokenRollback = new Mock(); brokenRollback.fail = 2; brokenRollback.restoreFailure = 1;
        try { MixerFormationTransaction.run(brokenRollback); throw new AssertionError(); }
        catch (IllegalStateException expected) { check(brokenRollback.restores == 3); }
    }
}
