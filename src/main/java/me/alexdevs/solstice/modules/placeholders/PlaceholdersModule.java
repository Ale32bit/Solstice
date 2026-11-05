package me.alexdevs.solstice.modules.placeholders;

import me.alexdevs.solstice.Solstice;

import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;

public class PlaceholdersModule extends ModuleBase.Toggleable {

    public static final String ENTITY = "entity";

    public PlaceholdersModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("placeholders"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        Placeholders.register(SolsticeIdentifier.of(ENTITY, "name").get(), (context, str) -> {
            if (!context.hasEntity()) {
                return PlaceholderResult.invalid("No entity!");
            }
            var entity = context.entity();
            return PlaceholderResult.value(entity.getName());
        });

        Placeholders.register(SolsticeIdentifier.of(ENTITY, "displayname").get(), (context, str) -> {
            if (!context.hasEntity()) {
                return PlaceholderResult.invalid("No entity!");
            }
            var entity = context.entity();
            return PlaceholderResult.value(entity.getDisplayName());
        });

        Placeholders.register(SolsticeIdentifier.of(ENTITY, "uuid").get(), (context, str) -> {
            if (!context.hasEntity()) {
                return PlaceholderResult.invalid("No entity!");
            }
            var entity = context.entity();
            return PlaceholderResult.value(entity.getStringUUID());
        });
    }
}
