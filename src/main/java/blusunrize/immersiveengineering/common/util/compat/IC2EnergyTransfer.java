package blusunrize.immersiveengineering.common.util.compat;

/** Bounded RF/EU accounting for an IC2 sink. Invalid callbacks fail conservatively. */
public final class IC2EnergyTransfer
{
    public interface Sink
    {
        double demand();
        /** Returns the part of offered EU that was not consumed. */
        double inject(double offered, double voltage);
    }
    private IC2EnergyTransfer() {}
    private static boolean finite(double value) { return !Double.isNaN(value) && !Double.isInfinite(value); }

    /** Returns accepted EU. Simulation never invokes inject. */
    public static double accepted(Sink sink, double amount, double voltage, boolean simulate)
    {
        if(sink==null || !finite(amount) || amount<=0 || !finite(voltage) || voltage<=0) return 0;
        double demand;
        try { demand=sink.demand(); }
        catch(RuntimeException failure) { return 0; }
        if(!finite(demand) || demand<=0) return 0;
        double offered=Math.min(amount,demand);
        if(simulate) return offered;
        double left;
        try { left=sink.inject(offered,voltage); }
        catch(RuntimeException failure) { return offered; }
        // A broken callback may have received all offered EU. Do not credit an uncertain refund.
        if(!finite(left) || left<0 || left>offered) return offered;
        return offered-left;
    }

    /** RF that can be stored from an EU offer, rounded down without exceeding that offer. */
    public static int receivableRF(int capacity, int stored, int rfPerEU, double amountEU)
    {
        if(capacity<=0 || stored<0 || stored>=capacity || rfPerEU<=0 || !finite(amountEU) || amountEU<=0) return 0;
        int room=capacity-stored;
        int result=(int)Math.min((double)room,Math.floor(amountEU*rfPerEU));
        // Floating point multiplication can round up to an integer at a boundary.
        while(result>0 && result/(double)rfPerEU>amountEU) result--;
        return result;
    }

    /** Maximum useful EU offer for a valid, non-full RF buffer. */
    public static double demandEU(int capacity, int stored, int rfPerEU)
    {
        if(capacity<=0 || stored<0 || stored>=capacity || rfPerEU<=0) return 0;
        return (capacity-stored)/(double)rfPerEU;
    }

    /** Round paid RF up, never down, so fractional accepted EU cannot create free energy. */
    public static int chargedRF(int offeredRF, int rfPerEU, double acceptedEU)
    {
        if(offeredRF<=0 || rfPerEU<=0) return 0;
        double total=offeredRF/(double)rfPerEU;
        if(!finite(acceptedEU) || acceptedEU<0 || acceptedEU>total) return offeredRF;
        if(acceptedEU==0) return 0;
        int charged=(int)Math.min(offeredRF,Math.ceil(acceptedEU*rfPerEU));
        // Multiplication can round a value just above an integer down to it.
        // Compare the resulting payment in EU as well, without exceeding the offer.
        if(charged<offeredRF && charged/(double)rfPerEU<acceptedEU) charged++;
        return charged;
    }
}
