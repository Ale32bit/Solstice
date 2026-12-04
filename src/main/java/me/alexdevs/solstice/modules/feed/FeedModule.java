package me.alexdevs.solstice.modules.feed;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.feed.commands.FeedCommand;
import me.alexdevs.solstice.modules.feed.data.FeedLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;

public class FeedModule extends ModuleBase.Toggleable {
    private static final int MAX_FOOD_LEVEL = 20;

    public FeedModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("feed"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(FeedLocale.MODULE);

        commands.add(new FeedCommand(this));
    }

    public void feed(ServerPlayer player) {
        player.getFoodData().setFoodLevel(MAX_FOOD_LEVEL);
        player.getFoodData().setSaturation(MAX_FOOD_LEVEL);
    }
}
