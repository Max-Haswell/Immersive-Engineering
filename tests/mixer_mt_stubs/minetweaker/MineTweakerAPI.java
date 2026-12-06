package minetweaker;
import java.util.*;
public class MineTweakerAPI {public static List<IUndoableAction> actions=new ArrayList<IUndoableAction>(); public static void apply(IUndoableAction a){a.apply();actions.add(a);} }
