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
        public void setSize(Stack s, int size) { s.count = size; }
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
        check(plan != null && plan.get(0).count == 64 && plan.get(1).count == 6);
        check(ClocheOutputPlanner.plan(Arrays.asList((Stack)null), Arrays.asList(new Stack("a",65)), OPS) == null);
        Stack partial=new Stack("a",60); Stack overflow=new Stack("a",12);
        plan=ClocheOutputPlanner.plan(Arrays.asList(partial, null), Arrays.asList(overflow), OPS);
        check(plan != null && plan.get(0).count==64 && plan.get(1).count==8);
        check(partial.count==60 && overflow.count==12);
        Stack another=new Stack("a",61);
        plan=ClocheOutputPlanner.plan(Arrays.asList(partial,another), Arrays.asList(new Stack("a",7)), OPS);
        check(plan != null && plan.get(0).count==64 && plan.get(1).count==64);
        check(ClocheOutputPlanner.plan(Arrays.asList(partial,another), Arrays.asList(new Stack("a",8)), OPS)==null);
        check(partial.count==60 && another.count==61);
        ClocheOutputPlanner.StackOps<Stack> dynamic=new ClocheOutputPlanner.StackOps<Stack>() {
            public Stack copy(Stack s) { return new Stack(s.type,s.count); }
            public boolean matches(Stack a,Stack b) { return a.type.equals(b.type); }
            public int size(Stack s) { return s.count; }
            public int limit(Stack s) { return s.count>4 ? 4 : 64; }
            public void add(Stack s,int n) { s.count+=n; }
            public void setSize(Stack s,int n) { s.count=n; }
        };
        Stack original=new Stack("a",4);
        plan=ClocheOutputPlanner.plan(Arrays.asList(original,null),Arrays.asList(new Stack("a",1)),dynamic);
        check(plan!=null && plan.get(0).count==4 && plan.get(1).count==1 && original.count==4);
        check(ClocheOutputPlanner.plan(Arrays.asList((Stack)null),Arrays.asList(new Stack("a",5)),dynamic)==null);
        Stack left=new Stack("a",2),right=new Stack("a",2);
        plan=ClocheOutputPlanner.plan(Arrays.asList(left,right),Arrays.asList(new Stack("a",3)),dynamic);
        check(plan!=null && plan.get(0).count==4 && plan.get(1).count==3 && left.count==2 && right.count==2);

        check(ClocheOutputPlanner.plan(Arrays.asList(new Stack("a",0)), Arrays.asList(new Stack("a",1)), OPS)==null);
    }
}
