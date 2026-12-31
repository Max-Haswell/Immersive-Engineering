package dan200.computercraft.api.peripheral;

/**
 * Compile-time stub of ComputerCraft's IPeripheral.
 */
public interface IPeripheral
{
    String getType();

    String[] getMethodNames();

    Object[] callMethod(IComputerAccess computer, dan200.computercraft.api.lua.ILuaContext context, int method, Object[] arguments)
            throws dan200.computercraft.api.lua.LuaException, InterruptedException;

    void attach(IComputerAccess computer);

    void detach(IComputerAccess computer);

    boolean equals(IPeripheral other);
}
