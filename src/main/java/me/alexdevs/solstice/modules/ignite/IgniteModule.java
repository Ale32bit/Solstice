package me.alexdevs.solstice.modules.ignite;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.ignite.commands.IgniteCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

public class IgniteModule extends ModuleBase.Toggleable {
    public static final int DEFAULT_TICKS = 200;
    

    public IgniteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("ignite"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new IgniteCommand(this));
    }

    public void ignite(ServerPlayer player, Integer ticks) {
        player.setRemainingFireTicks(ticks == null ? DEFAULT_TICKS : ticks);
    }
}
