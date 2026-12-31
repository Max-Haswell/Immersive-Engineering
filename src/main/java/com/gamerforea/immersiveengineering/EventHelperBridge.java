package com.gamerforea.immersiveengineering;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Configuration;

import java.lang.reflect.Method;

/**
 * Рефлексивный мост к модулю EventHelper.
 *
 * <p>Мод общается с EventHelper только через рефлексию, поэтому клиентская сборка
 * не требует EventHelper в classpath и не ломается при его отсутствии. Если EventHelper
 * отсутствует, все защищённые проверки (cantBreak/cantDamage) возвращают false —
 * т.е. защитные функции не активны, но игра остаётся рабочей. На сервере, где
 * EventHelper присутствует, мост делегирует вызовы в EventHelper, и gamerforEA-фиксы
 * работают в полном объёме.</p>
 */
public final class EventHelperBridge
{
	private static final String EH_UTIL = "com.gamerforea.eventhelper.util.EventUtils";
	private static final String EH_FAST = "com.gamerforea.eventhelper.util.FastUtils";

	private static final boolean AVAILABLE;
	private static Method cantBreakInt;
	private static Method cantBreakDouble;
	private static Method cantDamage;
	private static Method getConfig;
	private static Method getFake;

	static
	{
		boolean avail = false;
		try
		{
			Class<?> utils = Class.forName(EH_UTIL);
			Class<?> fast = Class.forName(EH_FAST);
			cantBreakInt = utils.getMethod("cantBreak", EntityPlayer.class, int.class, int.class, int.class);
			cantBreakDouble = utils.getMethod("cantBreak", EntityPlayer.class, double.class, double.class, double.class);
			cantDamage = utils.getMethod("cantDamage", Entity.class, Entity.class);
			getConfig = fast.getMethod("getConfig", String.class);
			getFake = fast.getMethod("getFake", World.class, GameProfile.class);
			avail = true;
		}
		catch (Throwable ignored)
		{
			avail = false;
		}
		AVAILABLE = avail;
	}

	/** EventHelper присутствует в classpath и успешно инициализирован. */
	public static boolean isAvailable()
	{
		return AVAILABLE;
	}

	/** Запретить разрушение блока: true — разрушение запрещено. */
	public static boolean cantBreak(EntityPlayer player, int x, int y, int z)
	{
		if (!AVAILABLE || player == null)
			return false;
		Object r = invoke(cantBreakInt, player, x, y, z);
		return r instanceof Boolean && (Boolean) r;
	}

	/** Запретить разрушение блока (двойная координата). */
	public static boolean cantBreak(EntityPlayer player, double x, double y, double z)
	{
		if (!AVAILABLE || player == null)
			return false;
		Object r = invoke(cantBreakDouble, player, x, y, z);
		return r instanceof Boolean && (Boolean) r;
	}

	/** Запретить повреждение цели: true — повреждение запрещено. */
	public static boolean cantDamage(Entity damager, Entity damagee)
	{
		if (!AVAILABLE || damager == null)
			return false;
		Object r = invoke(cantDamage, damager, damagee);
		return r instanceof Boolean && (Boolean) r;
	}

	/** Загрузить конфиг EventHelper. Вернёт null, если EventHelper отсутствует. */
	public static Configuration getConfig(String cfgName)
	{
		if (!AVAILABLE)
			return null;
		Object r = invoke(getConfig, cfgName);
		return r instanceof Configuration ? (Configuration) r : null;
	}

	/** Получить FakePlayer для профиля. Вернёт null, если EventHelper отсутствует. */
	public static net.minecraftforge.common.util.FakePlayer getFake(World world, GameProfile profile)
	{
		if (!AVAILABLE)
			return null;
		Object r = invoke(getFake, world, profile);
		return r instanceof net.minecraftforge.common.util.FakePlayer ? (net.minecraftforge.common.util.FakePlayer) r : null;
	}

	private static Object invoke(Method m, Object target, Object... args)
	{
		if (m == null)
			return null;
		try
		{
			return m.invoke(target, args);
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}
}
