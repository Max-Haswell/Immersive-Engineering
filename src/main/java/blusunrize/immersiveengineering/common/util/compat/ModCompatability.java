package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.common.Config;


public class ModCompatability
{
	public static double convertRFtoEU(int rf, int maxTier)
	{
		return EnergyConversionMath.rfToEu(rf,Config.getInt("euConversion"));
	}
	public static int convertEUtoRF(double eu)
	{
		return EnergyConversionMath.euToRf(eu,Config.getInt("euConversion"));
	}
}