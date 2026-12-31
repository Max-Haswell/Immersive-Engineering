package com.gamerforea.immersiveengineering;

import blusunrize.immersiveengineering.common.util.IELogger;
import com.gamerforea.eventhelper.util.FastUtils;
import net.minecraftforge.common.config.Configuration;

public final class EventConfig
{
	public static boolean logDimensionConnectionsRemoving = false;
	public static boolean preventDimensionConnectionsRemoving = false;

	static
	{
		init();
	}

	public static void init()
	{
		try
		{
			final Configuration cfg = FastUtils.getConfig("ImmersiveEngineering");
			String c = Configuration.CATEGORY_GENERAL;

			logDimensionConnectionsRemoving = cfg.getBoolean("logDimensionConnectionsRemoving", c, logDimensionConnectionsRemoving, "Логирование удаления проводов при отсутствии их игрового мира");
			preventDimensionConnectionsRemoving = cfg.getBoolean("preventDimensionConnectionsRemoving", c, preventDimensionConnectionsRemoving, "Запрет удаления проводов при отсутствии их игрового мира");

			cfg.save();
		}
		catch (final Throwable throwable)
		{
			IELogger.error("Failed load config. Use default values. " + throwable);
		}
	}
}
