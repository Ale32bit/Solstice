package me.alexdevs.solstice.modules.enderchest;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.enderchest.commands.EnderChestCommand;
import me.alexdevs.solstice.modules.enderchest.data.EnderChestLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
public class EnderChestModule extends ModuleBase.Toggleable {
    

    public EnderChestModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("enderchest"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(EnderChestLocale.LOCALE);

        commands.add(new EnderChestCommand(this));
    }
}
