package blusunrize.immersiveengineering.common.util.compat;

public class ThermalDynamicsHelper extends IECompatModule
{
    @Override public void preInit() {}
    @Override public void init() {}
    @Override public void postInit() { ThermalBottlingRecipes.registerDynamics(); }
}
