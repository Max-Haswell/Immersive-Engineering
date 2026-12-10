import java.util.Arrays;
import blusunrize.immersiveengineering.api.crafting.MixerIngredientAllocation;

public final class MixerIngredientAllocationTest {
    private static void equal(int[] expected, int[] actual) {
        if (!Arrays.equals(expected, actual)) throw new AssertionError(Arrays.toString(actual));
    }
    public static void main(String[] args) {
        // The first ingredient matches both slots; the second only matches slot zero.
        equal(new int[]{1, 1}, MixerIngredientAllocation.allocate(new int[]{1, 1}, new int[]{1, 1}, new boolean[][]{{true, true}, {true, false}}));
        equal(new int[]{2, 1}, MixerIngredientAllocation.allocate(new int[]{3}, new int[]{2, 1}, new boolean[][]{{true, true}}));
        equal(null, MixerIngredientAllocation.allocate(new int[]{2, 2}, new int[]{3}, new boolean[][]{{true}, {true}}));
        equal(new int[]{0}, MixerIngredientAllocation.allocate(new int[]{}, new int[]{7}, new boolean[][]{}));
        equal(null, MixerIngredientAllocation.allocate(new int[]{0}, new int[]{1}, new boolean[][]{{true}}));
        equal(null, MixerIngredientAllocation.allocate(new int[]{1}, new int[]{-1}, new boolean[][]{{true}}));
        equal(null, MixerIngredientAllocation.allocate(new int[]{1}, new int[]{1}, new boolean[][]{{}}));
        equal(null, MixerIngredientAllocation.allocate(new int[]{Integer.MAX_VALUE, 1}, new int[]{1}, new boolean[][]{{true}, {true}}));
        equal(new int[]{0,2},MixerIngredientAllocation.allocateCompact(new int[]{2},new int[]{3,2},new boolean[][]{{true,true}}));
        equal(new int[]{1,1},MixerIngredientAllocation.allocateCompact(new int[]{1,1},new int[]{3,1},new boolean[][]{{true,true},{true,false}}));
        equal(new int[]{1,0},MixerIngredientAllocation.allocateCompact(new int[]{1},new int[]{1,1},new boolean[][]{{true,true}}));
        equal(null,MixerIngredientAllocation.allocateCompact(new int[]{1},new int[]{-1},new boolean[][]{{true}}));
        equal(null,MixerIngredientAllocation.allocateCompact(new int[]{1},new int[]{1},new boolean[][]{{}}));

    }
}
