package me.alexdevs.solstice.modules.teleportOffline;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.teleportOffline.commands.TeleportOfflineCommand;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

public class TeleportOfflineModule extends ModuleBase.Toggleable {
    

    public TeleportOfflineModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("teleportoffline"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new TeleportOfflineCommand(this));
    }

    public void teleport(ServerPlayer player, ServerLocation location) {
        location.teleport(player, true);
    }
}
