package me.alexdevs.solstice.modules.heal;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.heal.commands.HealCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.heal.data.HealLocale;

public class HealModule extends ModuleBase.Toggleable {
    public HealModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("heal"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(HealLocale.MODULE);

        commands.add(new HealCommand(this));
    }
}
