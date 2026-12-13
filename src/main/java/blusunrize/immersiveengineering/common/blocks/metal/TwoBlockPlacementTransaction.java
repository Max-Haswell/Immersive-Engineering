package blusunrize.immersiveengineering.common.blocks.metal;

/**
 * Transaction policy for a future two-block placement adapter. This class does not
 * touch a world, decide permissions, debit a stack, or install a machine.
 * Placement and removal policies share a per-thread guard; adapters must also
 * guard their own direct world operations.
 */
public final class TwoBlockPlacementTransaction
{
    public enum Result { REJECTED, PLACED, UNCERTAIN }
    public interface Operations
    {
        /** Pure snapshot check: source/actor and both cells match the indicated state. */
        boolean valid(int placedMask);
        /** A foreign permission callback, checked against a fresh valid() after every call. */
        boolean permitted(int part);
        /** A failed or throwing write may still have changed its cell. */
        boolean place(int part);
        /** Final initialization, possibly invoking callbacks. False may still have side effects. */
        boolean finish();
        /**
         * Restore an attempted cell only if the adapter identifies its own unchanged
         * write and verifies its tile state, inventory, energy and linked resources.
         * Return true only when that cell is known to be back in its original state
         * (including a failed write that never changed it). Never overwrite a foreign
         * replacement, even if it has the same block type.
         */
        boolean rollback(int part);
    }
    private boolean check(Operations ops,int mask)
    {
        if(!ops.valid(mask))return false;
        for(int part=0;part<2;part++)
            if(!ops.permitted(part) || !ops.valid(mask))return false;
        return true;
    }
    /**
     * UNCERTAIN means a write was attempted but its rollback could not be proved.
     * A future caller must not both refund an item and leave a placed machine.
     * REJECTED guarantees only that this adapter's attempted writes were restored;
     * it cannot undo unrelated effects of third-party callbacks.
     */
    public Result place(Operations ops)
    {
        if(ops==null || !TwoBlockTransactionGuard.enter())return Result.REJECTED;
        int attempted=0;
        try
        {
            if(!check(ops,0))return Result.REJECTED;
            attempted=1;
            if(!ops.place(0) || !check(ops,1))return rollback(ops,attempted);
            attempted=2;
            if(!ops.place(1) || !check(ops,3))return rollback(ops,attempted);
            if(!ops.finish() || !check(ops,3))return rollback(ops,attempted);
            return Result.PLACED;
        }
        catch(RuntimeException failure)
        {
            return attempted==0 ? Result.REJECTED : rollback(ops,attempted);
        }
        finally { TwoBlockTransactionGuard.exit(); }
    }
    private Result rollback(Operations ops,int attempted)
    {
        boolean clean=true;
        for(int part=attempted-1;part>=0;part--)
        {
            try { if(!ops.rollback(part))clean=false; }
            catch(RuntimeException failure) { clean=false; }
        }
        // Rollback callbacks may have changed an earlier cell or the actor again.
        if(clean)try { clean=ops.valid(0); } catch(RuntimeException failure) { clean=false; }
        return clean?Result.REJECTED:Result.UNCERTAIN;
    }
}
