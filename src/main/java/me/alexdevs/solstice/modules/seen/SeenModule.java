package me.alexdevs.solstice.modules.seen;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.seen.commands.SeenCommand;
import me.alexdevs.solstice.modules.seen.data.SeenLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
public class SeenModule extends ModuleBase.Toggleable {
    

    public SeenModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("seen"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(SeenLocale.MODULE);

        commands.add(new SeenCommand(this));
    }
}
