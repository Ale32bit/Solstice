package me.alexdevs.solstice.core.coreModule;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.events.SolsticeEvents;
import me.alexdevs.solstice.api.events.WorldSaveCallback;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.core.coreModule.commands.PingCommand;
import me.alexdevs.solstice.core.coreModule.commands.ServerStatCommand;
import me.alexdevs.solstice.core.coreModule.commands.SolsticeCommand;
import me.alexdevs.solstice.core.coreModule.data.CoreConfig;
import me.alexdevs.solstice.core.coreModule.data.CoreLocale;
import me.alexdevs.solstice.core.coreModule.data.CorePlayerData;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.UserCache;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class CoreModule extends ModuleBase {
    private final AtomicReference<MinecraftServer> serverRef;
    private final Scheduler scheduler;
    private final UserCache userCache;

    public CoreModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler, UserCache userCache) {
        super(Solstice.ID.withPath("core"), configManager, localeManager, serverData, playerData);
        this.serverRef = serverRef;
        this.scheduler = scheduler;
        this.userCache = userCache;
    }

    @Override
    public void init() {
        registerConfig(CoreConfig.class, CoreConfig::new);
        registerSharedLocale(CoreLocale.SHARED);
        registerLocale(CoreLocale.MODULE);
        registerPlayerData(CorePlayerData.class, CorePlayerData::new);

        commands.add(new SolsticeCommand(this));
        commands.add(new ServerStatCommand(this));
        commands.add(new PingCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            userCache.add(handler.getPlayer().getGameProfile());
            var player = handler.getPlayer();
            var playerData = playerData().get(player).getData(CorePlayerData.class);
            var playerName = PlayerUtils.getName(player.getGameProfile());
            playerData.username = playerName;
            playerData.lastSeenDate = new Date();
            playerData.ipAddress = handler.getPlayer().getIpAddress();

            if (playerData.firstJoinedDate == null) {
                Solstice.LOGGER.info("Player {} joined for the first time!", playerName);
                playerData.firstJoinedDate = new Date();
                SolsticeEvents.WELCOME.invoker().onWelcome(player, server);
            }

            if (playerData.username != null && !playerData.username.equals(playerName)) {
                Solstice.LOGGER.info("Player {} has changed their username from {}", playerName, playerData.username);
                SolsticeEvents.USERNAME_CHANGE.invoker().onUsernameChange(player, playerData.username);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            var playerData = playerData().get(handler.getPlayer()).getData(CorePlayerData.class);
            playerData.lastSeenDate = new Date();
            playerData.logoffPosition = new ServerLocation(handler.getPlayer());
            scheduler.schedule(() -> {
                playerData().dispose(handler.getPlayer().getUUID());
            }, 1, TimeUnit.SECONDS);
        });

        WorldSaveCallback.EVENT.register((server, suppressLogs, flush, force) -> {
            var uuids = server.getPlayerList().getPlayers().stream().map(Entity::getUUID).toList();
            playerData().disposeMissing(uuids);
        });
    }

    public static CoreConfig getConfig() {
        return Solstice.getInstance().getCoreComponent().configManager().getData(CoreConfig.class);
    }

    public static CorePlayerData getPlayerData(UUID uuid) {
        return Solstice.getInstance().getCoreComponent().playerData().get(uuid).getData(CorePlayerData.class);
    }

    public static String getUsername(MinecraftServer server, UUID uuid) {
        //? >= 1.21.11
        //var profile = server.services().profileResolver().fetchById(uuid);
        //? < 1.21.11
        var profile = server.getProfileCache().get(uuid);


        if (profile.isPresent()) {
            return PlayerUtils.getName(profile.get());
        }

        return uuid.toString();
    }
}
