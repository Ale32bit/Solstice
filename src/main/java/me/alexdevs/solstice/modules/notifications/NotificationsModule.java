package me.alexdevs.solstice.modules.notifications;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.afk.AfkModule;
import me.alexdevs.solstice.modules.notifications.commands.NotificationsCommand;
import me.alexdevs.solstice.modules.notifications.data.NotificationsConfig;
import me.alexdevs.solstice.modules.notifications.data.NotificationsLocale;
import me.alexdevs.solstice.modules.notifications.data.NotificationsPlayerData;
import me.alexdevs.solstice.modules.notifications.data.PlayerNotificationSettings;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class NotificationsModule extends ModuleBase.Toggleable {
    private static NotificationsModule instance;
    private final AfkModule afkModule;
    public NotificationsModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AfkModule afkModule) {
        super(Solstice.ID.withPath("notifications"), configManager, localeManager, serverData, playerData);
        this.afkModule = afkModule;
        instance = this;
    }

    @Override
    public void init() {
        registerConfig(NotificationsConfig.class, NotificationsConfig::new);
        registerLocale(NotificationsLocale.MODULE);
        registerPlayerData(NotificationsPlayerData.class, NotificationsPlayerData::new);

        commands.add(new NotificationsCommand(this));

        ServerMessageEvents.CHAT_MESSAGE.register((message, sourcePlayer, parameters) -> {
            var content = message.decoratedContent().getString().toLowerCase();

            sourcePlayer.getServer().getPlayerList().getPlayers().forEach(player -> {
                if (player.equals(sourcePlayer)) {
                    return;
                }

                var playerName = PlayerUtils.getName(player.getGameProfile()).toLowerCase();
                if (content.contains(playerName)) {
                    var settings = getPlayerSettings(player);
                    if (settings.onChat()) {
                        notifyPlayer(player);
                    }
                }
            });
        });
    }

    public static void notify(ServerPlayer player) {
        if (!instance.isEnabled())
            return;

        instance.notifyPlayer(player);
    }

    public NotificationsConfig getConfig() {
        return configManager().getData(NotificationsConfig.class);
    }

    public NotificationsPlayerData getPlayerData(ServerPlayer player) {
        return playerData().get(player).getData(NotificationsPlayerData.class);
    }

    public void setSound(ServerPlayer player, String soundId) {
        getPlayerData(player).soundId = soundId;
    }

    public void setPitch(ServerPlayer player, float pitch) {
        getPlayerData(player).pitch = pitch;
    }

    public void setVolume(ServerPlayer player, int percent) {
        getPlayerData(player).volume = percent / 100f;
    }

    public void setAfkOnly(ServerPlayer player, boolean value) {
        getPlayerData(player).afkOnly = value;
    }

    public void setOnChat(ServerPlayer player, boolean value) {
        getPlayerData(player).onChat = value;
    }

    public boolean toggle(ServerPlayer player) {
        var data = getPlayerData(player);
        data.enable = !data.enable;
        return data.enable;
    }

    public void reset(ServerPlayer player) {
        var data = getPlayerData(player);
        data.soundId = null;
        data.pitch = null;
        data.volume = null;
        data.afkOnly = null;
    }

    public boolean isEnabledFor(ServerPlayer player) {
        return getPlayerData(player).enable;
    }

    public PlayerNotificationSettings getPlayerSettings(ServerPlayer player) {
        var data = getPlayerData(player);
        var config = getConfig();

        return new PlayerNotificationSettings(
                data.soundId != null ? data.soundId : config.defaultValues.soundId,
                data.pitch != null ? data.pitch : config.defaultValues.pitch,
                data.volume != null ? data.volume : config.defaultValues.volume,
                data.afkOnly != null ? data.afkOnly : config.defaultValues.afkOnly,
                data.onChat != null ? data.onChat : config.defaultValues.onChat
        );
    }

    public boolean shouldNotify(ServerPlayer player) {
        if (!isEnabled())
            return false;

        var data = getPlayerData(player);
        var settings = getPlayerSettings(player);

        if (!data.enable)
            return false;

        if (afkModule.isEnabled()) {
            return afkModule.isPlayerAfk(player) || !settings.afkOnly();
        }

        return true;
    }

    public void notifyPlayer(ServerPlayer player) {
        if (!shouldNotify(player))
            return;

        var settings = getPlayerSettings(player);
        var id = SolsticeIdentifier.tryParse(settings.soundId());
        if (id == null) {
            return;
        }

        PlayerUtils.playSound(player,SoundEvent.createVariableRangeEvent(id.get()),settings.volume(),settings.pitch());
    }
}
