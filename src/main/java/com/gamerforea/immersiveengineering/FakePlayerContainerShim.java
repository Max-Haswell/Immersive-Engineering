package com.gamerforea.immersiveengineering;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Обёртка-замена {@code com.gamerforea.eventhelper.fake.FakePlayerContainerEntity}.
 *
 * <p>Когда EventHelper присутствует на сервере, делегирует все вызовы в реальный
 * {@code FakePlayerContainerEntity}. Когда EventHelper отсутствует (клиентская сборка),
 * ведёт себя как безопасный неоперирующий объект: cantBreak/cantDamage возвращают false
 * (защита выключена), writeToNBT/readFromNBT сохраняют/читают профиль для совместимости
 * сохранённых миров, а setRealPlayer/get просто запоминают данные без побочных эффектов.</p>
 */
public class FakePlayerContainerShim
{
	private static final String EH_FAKE = "com.gamerforea.eventhelper.fake.FakePlayerContainerEntity";
	private static final String KEY_NAME = "eventhelper_fakeName";
	private static final String KEY_UUID = "eventhelper_fakeUUID";

	private static Constructor<?> realCtor;
	private static Method realSetRealPlayer;
	private static Method realCantBreak;
	private static Method realCantDamage;
	private static Method realWriteToNBT;
	private static Method realReadFromNBT;
	private static Method realGet;

	static
	{
		try
		{
			Class<?> c = Class.forName(EH_FAKE);
			realCtor = c.getConstructor(GameProfile.class, Entity.class);
			realSetRealPlayer = c.getMethod("setRealPlayer", EntityPlayer.class);
			realCantBreak = c.getMethod("cantBreak", int.class, int.class, int.class);
			realCantDamage = c.getMethod("cantDamage", Entity.class);
			realWriteToNBT = c.getMethod("writeToNBT", NBTTagCompound.class);
			realReadFromNBT = c.getMethod("readFromNBT", NBTTagCompound.class);
			realGet = c.getMethod("get");
		}
		catch (Throwable ignored)
		{
			realCtor = null;
		}
	}

	private GameProfile profile;
	private final Entity entity;
	private final Object real;

	public FakePlayerContainerShim(GameProfile modFakeProfile, Entity entity)
	{
		this.profile = modFakeProfile;
		this.entity = entity;
		this.real = createReal(modFakeProfile, entity);
	}

	private static Object createReal(GameProfile modFakeProfile, Entity entity)
	{
		if (realCtor == null)
			return null;
		try
		{
			return realCtor.newInstance(modFakeProfile, entity);
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	public World getWorld()
	{
		return entity == null ? null : entity.worldObj;
	}

	public final EntityPlayer get()
	{
		Object r = invoke(realGet, real);
		return r instanceof EntityPlayer ? (EntityPlayer) r : null;
	}

	public final void setRealPlayer(EntityPlayer player)
	{
		if (real != null)
			invoke(realSetRealPlayer, real, player);
		if (player != null)
			this.profile = player.getGameProfile();
	}

	public final boolean cantBreak(int x, int y, int z)
	{
		if (real != null)
		{
			Object r = invoke(realCantBreak, real, x, y, z);
			return r instanceof Boolean && (Boolean) r;
		}
		return EventHelperBridge.cantBreak(get(), x, y, z);
	}

	public final boolean cantDamage(Entity target)
	{
		if (real != null)
		{
			Object r = invoke(realCantDamage, real, target);
			return r instanceof Boolean && (Boolean) r;
		}
		return EventHelperBridge.cantDamage(get(), target);
	}

	public final void writeToNBT(NBTTagCompound nbt)
	{
		if (real != null)
		{
			invoke(realWriteToNBT, real, nbt);
		}
		else if (this.profile != null)
		{
			nbt.setString(KEY_NAME, this.profile.getName());
			nbt.setString(KEY_UUID, this.profile.getId().toString());
		}
	}

	public final void readFromNBT(NBTTagCompound nbt)
	{
		if (real != null)
		{
			invoke(realReadFromNBT, real, nbt);
			return;
		}
		this.profile = readProfile(nbt, KEY_NAME, KEY_UUID);
	}

	private static GameProfile readProfile(NBTTagCompound nbt, String nameKey, String uuidKey)
	{
		String name = nbt.getString(nameKey);
		if (!name.isEmpty())
		{
			String uuid = nbt.getString(uuidKey);
			if (!uuid.isEmpty())
				try
				{
					return new GameProfile(UUID.fromString(uuid), name);
				}
				catch (Throwable ignored)
				{
				}
		}
		return null;
	}

	private static Object invoke(Method m, Object target, Object... args)
	{
		if (m == null || target == null)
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
