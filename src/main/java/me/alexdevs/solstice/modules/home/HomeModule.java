package me.alexdevs.solstice.modules.home;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.home.commands.*;
import me.alexdevs.solstice.modules.home.data.HomeConfig;
import me.alexdevs.solstice.modules.home.data.HomeLocale;
import me.alexdevs.solstice.modules.home.data.HomePlayerData;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
public class HomeModule extends ModuleBase.Toggleable {
    

    public HomeModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("home"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(HomeConfig.class, HomeConfig::new);
        registerPlayerData(HomePlayerData.class, HomePlayerData::new);
        registerLocale(HomeLocale.MODULE);

        commands.add(new HomeCommand(this));
        commands.add(new SetHomeCommand(this));
        commands.add(new HomesCommand(this));
        commands.add(new DeleteHomeCommand(this));
        commands.add(new HomeOtherCommand(this));
    }

    public HomePlayerData getData(UUID player) {
        return playerData().get(player).getData(HomePlayerData.class);
    }

    public HomeConfig getConfig() {
        return configManager().getData(HomeConfig.class);
    }

    public Optional<ServerLocation> getHome(UUID player, String name) {
        return Optional.ofNullable(getData(player).homes.get(name));
    }

    public List<String> getHomeNames(UUID player) {
        return List.copyOf(getData(player).homes.keySet());
    }

    public boolean deleteHome(UUID player, String name) {
        return getData(player).homes.remove(name) != null;
    }

    public int getMaxHomes(Predicate<String> allowedGroup) {
        var groups = getConfig().homes;
        var maxHomes = Integer.MIN_VALUE;
        for (var entry : groups.entrySet()) {
            if (allowedGroup.test(entry.getKey())) {
                maxHomes = Math.max(maxHomes, entry.getValue());
            }
        }
        return maxHomes;
    }

    public SetHomeResult setHome(UUID player, String name, ServerLocation location, boolean force, int maxHomes, boolean unlimited) {
        var homes = getData(player).homes;
        if (homes.containsKey(name) && !force) {
            return SetHomeResult.ALREADY_EXISTS;
        }

        homes.remove(name);
        if (!unlimited && homes.size() >= maxHomes) {
            return SetHomeResult.LIMIT_REACHED;
        }

        homes.put(name, location);
        return SetHomeResult.SET;
    }

    public HomeTeleportResult teleportHome(ServerPlayer player, String name, boolean force) {
        var home = getData(player.getUUID()).homes.get(name);
        if (home == null) {
            return HomeTeleportResult.NOT_FOUND;
        }

        if (force) {
            home.teleport(player);
            return HomeTeleportResult.TELEPORTED;
        }

        return home.safeTeleport(player)
                ? HomeTeleportResult.TELEPORTED
                : HomeTeleportResult.UNSAFE;
    }

    public HomeTeleportResult teleportHomeFor(ServerPlayer viewer, UUID owner, String name) {
        var home = getData(owner).homes.get(name);
        if (home == null) {
            return HomeTeleportResult.NOT_FOUND;
        }

        home.teleport(viewer);
        return HomeTeleportResult.TELEPORTED;
    }

    public enum SetHomeResult {
        SET,
        ALREADY_EXISTS,
        LIMIT_REACHED
    }

    public enum HomeTeleportResult {
        TELEPORTED,
        NOT_FOUND,
        UNSAFE
    }
}
