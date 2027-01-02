package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.common.Config;


public class ModCompatability
{
	public static double convertRFtoEU(int rf, int maxTier)
	{
		// Guard against a zero EU conversion rate in the config (division by zero)
		int euConversion = Config.getInt("euConversion");
		return euConversion>0 ? rf/(double)euConversion : 0;
	}
	public static int convertEUtoRF(double eu)
	{
		return (int)eu*Config.getInt("euConversion");
	}
}