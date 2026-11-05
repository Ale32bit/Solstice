package me.alexdevs.solstice.modules.announcement;

import eu.pb4.placeholders.api.PlaceholderContext;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.events.SolsticeEvents;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.text.Format;
import me.alexdevs.solstice.modules.announcement.data.AnnouncementConfig;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

import net.minecraft.server.MinecraftServer;

import java.util.Random;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import me.alexdevs.solstice.core.Scheduler;

public class AnnouncementModule extends ModuleBase.Toggleable {


    private ScheduledFuture<?> scheduledFuture = null;
    private int currentLine = 0;
    private final AtomicReference<MinecraftServer> serverRef;
    private final Scheduler scheduler;

    public AnnouncementModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        super(Solstice.ID.withPath("autoannouncement"), configManager, localeManager, serverData, playerData);
        this.serverRef = serverRef;
        this.scheduler = scheduler;
    }

    @Override
    public void init() {
        registerConfig(AnnouncementConfig.class, AnnouncementConfig::new);

        SolsticeEvents.READY.register((instance, server) -> {
            setup();
        });

        SolsticeEvents.RELOAD.register(instance -> {
            if (scheduledFuture != null) {
                scheduledFuture.cancel(false);
            }
            setup();
        });
    }

    private void setup() {
        currentLine = 0;
        if (getConfig().enable) {
            scheduledFuture = scheduler.scheduleAtFixedRate(this::announce, getConfig().delay, getConfig().delay, TimeUnit.SECONDS);
        }
    }

    public AnnouncementConfig getConfig() {
        return configManager().getData(AnnouncementConfig.class);
    }

    public void announce() {
        var lines = getConfig().announcements;
        if (lines.isEmpty())
            return;

        if (getConfig().pickRandomly) {
            currentLine = new Random().nextInt(lines.size());
        }

        currentLine %= lines.size();
        var line = lines.get(currentLine);
        currentLine++;

        serverRef.get().getPlayerList().getPlayers().forEach(player -> {
            if (line.permission() != null) {
                var result = line.result();
                if (result == null)
                    result = true;
                if (Permissions.check(player, line.permission()) != result) {
                    return;
                }
            }
            var playerContext = PlaceholderContext.of(player);
            player.sendSystemMessage(Format.parse(line.text(), playerContext));
        });

    }
}
