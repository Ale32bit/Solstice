package me.alexdevs.solstice.modules.timeBar;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.events.TimeBarEvents;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.timeBar.commands.TimeBarCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import me.alexdevs.solstice.core.Scheduler;

public class TimeBarModule extends ModuleBase.Toggleable {

    private static final ConcurrentLinkedDeque<TimeBar> timeBars = new ConcurrentLinkedDeque<>();
    private final AtomicReference<MinecraftServer> serverRef;
    private final Scheduler scheduler;

    public TimeBarModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        super(Solstice.ID.withPath("timebar"), configManager, localeManager, serverData, playerData);
        this.serverRef = serverRef;
        this.scheduler = scheduler;
    }

    @Override
    public void init() {
        commands.add(new TimeBarCommand(this));

        scheduler.scheduleAtFixedRate(this::updateBars, 0, 1, TimeUnit.SECONDS);
    }

    public void updateBars() {
        var server = serverRef.get();
        if (server == null)
            return;

        for (var timeBar : timeBars) {
            var remove = timeBar.elapse();
            TimeBarEvents.PROGRESS.invoker().onProgress(timeBar, server);

            var players = server.getPlayerList().getPlayers();
            showBar(players, timeBar);

            if (remove) {
                timeBars.remove(timeBar);
                TimeBarEvents.END.invoker().onEnd(timeBar, server);
                hideBar(players, timeBar);
            }
        }
    }

    private void showBar(Collection<ServerPlayer> players, TimeBar timeBar) {
        try {
            timeBar.getBossBar().setPlayers(players);
        } catch (Exception e) {
            Solstice.LOGGER.error("Error while showing boss bar to players", e);
        }
    }

    private void hideBar(Collection<ServerPlayer> players, TimeBar timeBar) {
        players.forEach(player -> {
            try {
                timeBar.getBossBar().removePlayer(player);
            } catch (Exception e) {
                Solstice.LOGGER.error("Error while hiding boss bar from players", e);
            }
        });
    }

    public TimeBar startTimeBar(String label, int seconds, BossEvent.BossBarColor color, BossEvent.BossBarOverlay style, boolean countdown) {
        var timeBar = new TimeBar(serverRef.get(), label, seconds, countdown, color, style);

        scheduler.schedule(() -> {
            timeBars.add(timeBar);

            var server = serverRef.get();
            var players = server.getPlayerList().getPlayers();
            showBar(players, timeBar);

            TimeBarEvents.START.invoker().onStart(timeBar, server);
            TimeBarEvents.PROGRESS.invoker().onProgress(timeBar, server);
        }, 0, TimeUnit.SECONDS);

        return timeBar;
    }

    public boolean cancelTimeBar(TimeBar timeBar) {
        var success = timeBars.remove(timeBar);
        if (success) {
            var players = serverRef.get().getPlayerList().getPlayers();
            hideBar(players, timeBar);
            TimeBarEvents.CANCEL.invoker().onCancel(timeBar, serverRef.get());
        }
        return success;
    }

    public boolean cancelTimeBar(UUID uuid) {
        var progressBar = timeBars.stream().filter(p -> p.getUuid().equals(uuid)).findFirst().orElse(null);
        if (progressBar == null) {
            return false;
        }

        return cancelTimeBar(progressBar);
    }
}
