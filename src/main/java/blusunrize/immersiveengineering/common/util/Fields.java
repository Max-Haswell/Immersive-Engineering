package blusunrize.immersiveengineering.common.util;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reflection helper for accessing private/protected Minecraft fields at
 * runtime. The mod ships reobfuscated to SRG names, so fields are looked up by
 * their SRG name first, with a fallback to the MCP name for deobfuscated dev
 * environments. Field objects are cached per (class, name) pair.
 */
public class Fields
{
	private static final Map<String, Field> CACHE = new ConcurrentHashMap<>();

	/**
	 * Get a Field by SRG name, falling back to the MCP name. The Field is made
	 * accessible. Returns null if the field cannot be found.
	 */
	public static Field get(Class<?> owner, String srgName, String mcpName)
	{
		String key = owner.getName() + "#" + srgName;
		Field f = CACHE.get(key);
		if (f != null)
			return f;
		try
		{
			f = owner.getDeclaredField(srgName);
		}
		catch(NoSuchFieldException ignored)
		{
			try
			{
				f = owner.getDeclaredField(mcpName);
			}
			catch(NoSuchFieldException e)
			{
				return null;
			}
		}
		f.setAccessible(true);
		CACHE.put(key, f);
		return f;
	}

	/** Get a Field by SRG name only (no MCP fallback). */
	public static Field get(Class<?> owner, String srgName)
	{
		return get(owner, srgName, srgName);
	}

	public static Object get(Object target, Class<?> owner, String srgName, String mcpName)
	{
		Field f = get(owner, srgName, mcpName);
		if (f == null)
			return null;
		try
		{
			return f.get(target);
		}
		catch(IllegalAccessException e)
		{
			IELogger.error("Reflection get failed for " + owner.getName() + "." + srgName + ": " + e);
			return null;
		}
	}

	public static void set(Object target, Class<?> owner, String srgName, String mcpName, Object value)
	{
		Field f = get(owner, srgName, mcpName);
		if (f == null)
			return;
		try
		{
			f.set(target, value);
		}
		catch(IllegalAccessException e)
		{
			IELogger.error("Reflection set failed for " + owner.getName() + "." + srgName + ": " + e);
		}
	}
}
