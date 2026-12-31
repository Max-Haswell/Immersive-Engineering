package gregtech.api.interfaces.tileentity;

/**
 * Compile-time stub of GregTech's IBasicEnergyContainer.
 * Only the members used by the mod's GregTechHelper are modelled.
 * At runtime the real GregTech provides this class.
 */
public interface IBasicEnergyContainer
{
    long getEUCapacity();

    long getInputVoltage();

    boolean inputEnergyFrom(byte side);

    boolean increaseStoredEnergyUnits(long aEnergy, boolean aSimulate);

    void decreaseStoredEnergyUnits(long aEnergy, boolean aSimulate);

    long getStoredEU();
}
