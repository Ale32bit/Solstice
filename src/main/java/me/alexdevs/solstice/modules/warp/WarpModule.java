package me.alexdevs.solstice.modules.warp;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.warp.commands.DeleteWarpCommand;
import me.alexdevs.solstice.modules.warp.commands.SetWarpCommand;
import me.alexdevs.solstice.modules.warp.commands.WarpCommand;
import me.alexdevs.solstice.modules.warp.commands.WarpsCommand;
import me.alexdevs.solstice.modules.warp.data.WarpLocale;
import me.alexdevs.solstice.modules.warp.data.WarpServerData;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class WarpModule extends ModuleBase.Toggleable {
    

    public WarpModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("warp"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(WarpLocale.MODULE);
        registerServerData(WarpServerData.class, WarpServerData::new);

        commands.add(new WarpCommand(this));
        commands.add(new WarpsCommand(this));
        commands.add(new SetWarpCommand(this));
        commands.add(new DeleteWarpCommand(this));
    }

    public boolean canUseWarp(ServerPlayer player, String warpName) {
        return Permissions.check(player, getPermissionNode("warps." + warpName), true);
    }

    public Optional<ServerLocation> getWarp(String name) {
        return Optional.ofNullable(getWarps().get(name));
    }

    public List<String> getWarpNames() {
        return List.copyOf(getWarps().keySet());
    }

    public void setWarp(String name, ServerLocation location) {
        getWarps().put(name, location);
    }

    public boolean deleteWarp(String name) {
        return getWarps().remove(name) != null;
    }

    public WarpTeleportResult teleportWarp(ServerPlayer player, String name) {
        var warp = getWarps().get(name);
        if (warp == null) {
            return WarpTeleportResult.NOT_FOUND;
        }

        warp.teleport(player);
        return WarpTeleportResult.TELEPORTED;
    }

    private Map<String, ServerLocation> getWarps() {
        return serverData().getData(WarpServerData.class).warps;
    }

    public enum WarpTeleportResult {
        TELEPORTED,
        NOT_FOUND
    }
}
