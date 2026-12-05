package com.gamerforea.immersiveengineering;

import com.gamerforea.eventhelper.fake.FakePlayerContainer;
import com.gamerforea.eventhelper.fake.FakePlayerContainerEntity;
import com.gamerforea.eventhelper.fake.FakePlayerContainerTileEntity;
import com.gamerforea.eventhelper.util.EventUtils;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.common.Loader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Configuration;
import java.io.File;

/** Isolates the optional EventHelper integration from code used by both distributions. */
public final class Protection {
    private static final boolean SERVER_BUILD = Boolean.parseBoolean("@IE_SERVER_BUILD@");

    private static boolean enabled() {
        return SERVER_BUILD && Loader.isModLoaded("EventHelper");
    }

    public static Configuration getConfig(String name) {
        if (enabled()) return EventHelperBridge.getConfig(name);
        Configuration config = new Configuration(new File(Loader.instance().getConfigDir(), name + ".cfg"));
        config.load();
        return config;
    }

    public static boolean cantBreak(EntityPlayer player, int x, int y, int z) {
        return enabled() && EventHelperBridge.cantBreak(player, x, y, z);
    }

    public static boolean cantInteract(EntityPlayer player, net.minecraft.item.ItemStack stack, int x, int y, int z, int side) {
        return enabled() && EventHelperBridge.cantInteract(player, stack, x, y, z, side);
    }

    public static boolean cantDamage(Entity player, Entity target) {
        return enabled() && EventHelperBridge.cantDamage(player, target);
    }

    public static final class Owner {
        private final Backend backend;
        public Owner(GameProfile profile, Entity entity) {
            backend = enabled() ? EventHelperBridge.owner(profile, entity) : null;
        }
        public void setRealPlayer(EntityPlayer player) { if (backend != null) backend.setRealPlayer(player); }
        public boolean cantBreak(int x, int y, int z) { return backend != null && backend.cantBreak(x, y, z); }
        public boolean cantDamage(Entity entity) { return backend != null && backend.cantDamage(entity); }
        public EntityPlayer get() { return backend == null ? null : backend.get(); }
        public void readFromNBT(NBTTagCompound nbt) { if (backend != null) backend.readFromNBT(nbt); }
        public void writeToNBT(NBTTagCompound nbt) { if (backend != null) backend.writeToNBT(nbt); }
    }

    /** A tile keeps its real owner even when EventHelper is optional on an integrated client. */
    public static final class TileOwner {
        private final TileBackend backend;
        private String name = "", uuid = "";
        public TileOwner(net.minecraft.tileentity.TileEntity tile) {
            backend = enabled() ? EventHelperBridge.tileOwner(tile) : null;
        }
        public boolean hasOwner() { return !name.isEmpty() && !uuid.isEmpty(); }
        public void setRealPlayer(EntityPlayer player) {
            if (player == null || player.getGameProfile() == null || player.getGameProfile().getId() == null || player.getGameProfile().getName() == null) return;
            name = player.getGameProfile().getName();
            uuid = player.getGameProfile().getId().toString();
            if (backend != null) backend.setRealPlayer(player);
        }
        public boolean canInteract(net.minecraft.item.ItemStack stack, int x, int y, int z, int side) {
            return hasOwner() && (backend == null || backend.canInteract(stack, x, y, z, side));
        }
        public boolean canDamage(Entity target) {
            return target != null && hasOwner() && (backend == null || backend.canDamage(target));
        }
        public void writeToNBT(NBTTagCompound nbt) {
            if (hasOwner()) { nbt.setString("ownerName", name); nbt.setString("ownerUUID", uuid); }
        }
        public void readFromNBT(NBTTagCompound nbt) {
            name = nbt.getString("ownerName"); uuid = nbt.getString("ownerUUID");
            try { if (!uuid.isEmpty()) java.util.UUID.fromString(uuid); }
            catch (IllegalArgumentException invalid) { name = ""; uuid = ""; }
            if (backend != null) backend.readFromNBT(nbt);
        }
    }
    private interface TileBackend {
        void setRealPlayer(EntityPlayer player);
        boolean canInteract(net.minecraft.item.ItemStack stack, int x, int y, int z, int side);
        boolean canDamage(Entity target);
        void readFromNBT(NBTTagCompound nbt);
    }

    private interface Backend {
        void setRealPlayer(EntityPlayer player);
        boolean cantBreak(int x, int y, int z);
        boolean cantDamage(Entity target);
        EntityPlayer get();
        void readFromNBT(NBTTagCompound nbt);
        void writeToNBT(NBTTagCompound nbt);
    }

    /** This class must only be loaded when EventHelper is present. */
    private static final class EventHelperBridge {
        static Configuration getConfig(String name) { return com.gamerforea.eventhelper.config.ConfigUtils.getConfig(name); }
        static boolean cantBreak(EntityPlayer player, int x, int y, int z) { return EventUtils.cantBreak(player, x, y, z); }
        static boolean cantInteract(EntityPlayer player, net.minecraft.item.ItemStack stack, int x, int y, int z, int side) {
            return EventUtils.cantInteract(player, stack, x, y, z, net.minecraftforge.common.util.ForgeDirection.getOrientation(side));
        }
        static boolean cantDamage(Entity player, Entity target) { return EventUtils.cantDamage(player, target); }
        static TileBackend tileOwner(net.minecraft.tileentity.TileEntity tile) {
            final FakePlayerContainer fake = new FakePlayerContainerTileEntity(ModUtils.profile, tile);
            return new TileBackend() {
                public void setRealPlayer(EntityPlayer player) { fake.setRealPlayer(player); }
                public boolean canInteract(net.minecraft.item.ItemStack stack, int x, int y, int z, int side) {
                    return fake.getProfile() != null && !EventUtils.cantInteract(fake.get(), stack, x, y, z, net.minecraftforge.common.util.ForgeDirection.getOrientation(side));
                }
                public boolean canDamage(Entity target) {
                    return fake.getProfile() != null && !fake.cantDamage(target);
                }
                public void readFromNBT(NBTTagCompound nbt) { fake.readFromNBT(nbt); }
            };
        }
        static Backend owner(GameProfile profile, Entity entity) {
            final FakePlayerContainer fake = new FakePlayerContainerEntity(profile, entity);
            return new Backend() {
                public void setRealPlayer(EntityPlayer player) { fake.setRealPlayer(player); }
                public boolean cantBreak(int x, int y, int z) { return fake.cantBreak(x, y, z); }
                public boolean cantDamage(Entity target) { return fake.cantDamage(target); }
                public EntityPlayer get() { return fake.get(); }
                public void readFromNBT(NBTTagCompound nbt) { fake.readFromNBT(nbt); }
                public void writeToNBT(NBTTagCompound nbt) { fake.writeToNBT(nbt); }
            };
        }
    }
}
