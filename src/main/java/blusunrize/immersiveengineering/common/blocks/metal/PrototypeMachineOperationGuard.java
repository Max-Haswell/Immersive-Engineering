package blusunrize.immersiveengineering.common.blocks.metal;

/** Share the two-block transaction guard with legacy placement, removal and explosion. */
final class PrototypeMachineOperationGuard
{
    private PrototypeMachineOperationGuard() {}
    static boolean enter(){return TwoBlockTransactionGuard.enter();}
    static void exit(){TwoBlockTransactionGuard.exit();}
}
