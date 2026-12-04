package me.alexdevs.solstice.modules.heal;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.heal.commands.HealCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.heal.data.HealLocale;
import net.minecraft.world.entity.LivingEntity;

public class HealModule extends ModuleBase.Toggleable {
    public HealModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("heal"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(HealLocale.MODULE);

        commands.add(new HealCommand(this));
    }

    public void heal(LivingEntity entity) {
        entity.setHealth(entity.getMaxHealth());
    }
}
