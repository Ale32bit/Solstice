package me.alexdevs.solstice.modules.mute;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.mute.commands.MuteCommand;
import me.alexdevs.solstice.modules.mute.commands.UnmuteCommand;
import me.alexdevs.solstice.modules.mute.data.MuteLocale;
import me.alexdevs.solstice.modules.mute.data.MutePlayerData;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

import java.util.Collection;
import java.util.Date;
import java.util.UUID;

public class MuteModule extends ModuleBase.Toggleable {


    public MuteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("mute"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(MuteLocale.MODULE);
        registerPlayerData(MutePlayerData.class, MutePlayerData::new);

        commands.add(new MuteCommand(this));
        commands.add(new UnmuteCommand(this));

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((signedMessage, player, parameters) -> {
            if (isMuted(player.getUUID())) {
                player.sendSystemMessage(locale().get("youAreMuted"));
                return false;
            }
            return true;
        });
    }

    public MutePlayerData getPlayerData(UUID playerUuid) {
        return playerData().get(playerUuid).getData(MutePlayerData.class);
    }

    public void mutePlayers(Collection<UUID> playerIds, int seconds, Date now) {
        var expires = seconds == 0 ? null : new Date(now.getTime() + seconds * 1000L);

        for (var playerId : playerIds) {
            var data = getPlayerData(playerId);
            data.muted = true;
            if (expires != null) {
                data.mutedUntil = expires;
            }
        }

        playerData().saveAll();
    }

    public void unmutePlayers(Collection<UUID> playerIds) {
        for (var playerId : playerIds) {
            var data = getPlayerData(playerId);
            data.muted = false;
            data.mutedUntil = null;
        }

        playerData().saveAll();
    }

    public boolean isMuted(UUID playerUuid) {
        return isMuted(playerUuid, new Date());
    }

    public boolean isMuted(UUID playerUuid, Date now) {
        if (!isEnabled())
            return false;

        var data = getPlayerData(playerUuid);

        if (data.mutedUntil != null && now.after(data.mutedUntil)) {
            data.mutedUntil = null;
            data.muted = false;
        }

        return data.muted;
    }
}
