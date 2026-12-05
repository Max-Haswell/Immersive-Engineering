import java.util.Arrays;
import java.util.List;
import blusunrize.immersiveengineering.common.blocks.metal.ClocheOutputPlanner;

public final class ClocheOutputPlannerTest {
    static final class Stack { String type; int count; Stack(String t, int n) { type=t; count=n; } }
    static final ClocheOutputPlanner.StackOps<Stack> OPS = new ClocheOutputPlanner.StackOps<Stack>() {
        public Stack copy(Stack s) { return new Stack(s.type, s.count); }
        public boolean matches(Stack a, Stack b) { return a.type.equals(b.type); }
        public int size(Stack s) { return s.count; }
        public int limit(Stack s) { return 64; }
        public void add(Stack s, int amount) { s.count += amount; }
    };
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    public static void main(String[] args) {
        Stack wheat = new Stack("wheat", 62);
        List<Stack> current = Arrays.asList(wheat, new Stack("stone",64), null, null);
        List<Stack> plan = ClocheOutputPlanner.plan(current, Arrays.asList(new Stack("wheat",2), new Stack("seeds",1)), OPS);
        check(plan != null && plan.get(0).count == 64 && plan.get(2).type.equals("seeds"));
        check(wheat.count == 62 && current.get(2) == null);
        check(ClocheOutputPlanner.plan(Arrays.asList(wheat, new Stack("stone",64)), Arrays.asList(new Stack("wheat",2),new Stack("seeds",1)), OPS) == null);
        check(wheat.count == 62);
        plan = ClocheOutputPlanner.plan(Arrays.asList(null, null), Arrays.asList(new Stack("a",40),new Stack("a",30)), OPS);
        check(plan != null && plan.get(0).count == 40 && plan.get(1).count == 30);
        check(ClocheOutputPlanner.plan(Arrays.asList((Stack)null), Arrays.asList(new Stack("a",65)), OPS) == null);
    }
}
