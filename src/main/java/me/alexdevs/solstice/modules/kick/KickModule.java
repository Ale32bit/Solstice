package me.alexdevs.solstice.modules.kick;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.kick.commands.KickCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class KickModule extends ModuleBase.Toggleable {

    public KickModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("kick"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new KickCommand(this));
    }

    public void kick(ServerPlayer target, Component reason) {
        target.connection.disconnect(reason);
    }
}
