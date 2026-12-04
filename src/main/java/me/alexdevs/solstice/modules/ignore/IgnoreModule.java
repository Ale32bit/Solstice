package me.alexdevs.solstice.modules.ignore;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.events.AllowP2PMessageCallback;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.ignore.commands.IgnoreCommand;
import me.alexdevs.solstice.modules.ignore.commands.IgnoreListCommand;
import me.alexdevs.solstice.modules.ignore.data.IgnoreLocale;
import me.alexdevs.solstice.modules.ignore.data.IgnorePlayerData;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;
public class IgnoreModule extends ModuleBase.Toggleable {


    public IgnoreModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("ignore"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(IgnoreLocale.MODULE);
        registerPlayerData(IgnorePlayerData.class, IgnorePlayerData::new);

        commands.add(new IgnoreCommand(this));
        commands.add(new IgnoreListCommand(this));

        AllowP2PMessageCallback.ALLOW_MESSAGE.register((player, receiver, message) -> !isIgnoring(receiver, player));
    }

    public IgnorePlayerData getPlayerData(UUID playerUuid) {
        return playerData().get(playerUuid).getData(IgnorePlayerData.class);
    }

    public List<UUID> getIgnoredPlayers(UUID playerUuid) {
        return List.copyOf(getPlayerData(playerUuid).ignoredPlayers);
    }

    public IgnoreToggleResult toggleIgnore(UUID owner, UUID target) {
        if (owner.equals(target)) {
            return IgnoreToggleResult.SELF;
        }

        var ignoredPlayers = getPlayerData(owner).ignoredPlayers;
        if (ignoredPlayers.remove(target)) {
            return IgnoreToggleResult.UNIGNORED;
        }

        ignoredPlayers.add(target);
        return IgnoreToggleResult.IGNORED;
    }

    public boolean isIgnoring(ServerPlayer player, ServerPlayer target) {
        if(!isEnabled())
            return false;

        return getPlayerData(player.getUUID()).ignoredPlayers.contains(target.getUUID()) && !Permissions.check(target, this.getPermissionNode("exempt"), 2);
    }

    public enum IgnoreToggleResult {
        IGNORED,
        UNIGNORED,
        SELF
    }
}
