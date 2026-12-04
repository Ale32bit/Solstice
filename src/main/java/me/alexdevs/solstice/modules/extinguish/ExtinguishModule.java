package me.alexdevs.solstice.modules.extinguish;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.extinguish.commands.ExtinguishCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
public class ExtinguishModule extends ModuleBase.Toggleable {
    

    public ExtinguishModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("extinguish"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new ExtinguishCommand(this));
    }

    public void extinguish(ServerPlayer player) {
        player.clearFire();
    }
}
