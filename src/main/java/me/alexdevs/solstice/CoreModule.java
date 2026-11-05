package me.alexdevs.solstice;

import dagger.Module;
import dagger.Provides;
import me.alexdevs.solstice.api.config.ConfigDataManager;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.TickQueue;
import me.alexdevs.solstice.core.ToggleableConfig;
import me.alexdevs.solstice.core.UserCache;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.configurate.ConfigurateException;

import javax.inject.Singleton;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Binds the existing {@code Solstice.*} static managers into the Dagger graph instead of
 * duplicating them.
 */
@Module
public interface CoreModule {

    @Provides
    @Singleton
    static IConfigDataManager configManager() {
        try {
            return new ConfigDataManager(Paths.configDirectory.resolve("config.conf"))
                    .load()
                    .save();
        }
        catch (ConfigurateException e) {
            Solstice.LOGGER.error("Error while loading Solstice config! Refusing to continue!", e);
            throw new RuntimeException(e);
        }
    }

    @Provides
    @Singleton
    static LocaleManager localeManager() {
        var localeManager = new LocaleManager(Paths.configDirectory.resolve("locale.json"));

        try {
            localeManager.load();
            localeManager.save();
        }
        catch (Exception e) {
            Solstice.LOGGER.error("Error while loading Solstice locale!", e);
        }
        return localeManager;
    }

    @Provides
    @Singleton
    static ServerData serverData() {
        return new ServerData();
    }

    @Provides
    @Singleton
    static PlayerDataManager playerData() {
        return new PlayerDataManager();
    }

    @Provides
    @Singleton
    static TickQueue tickQueue() {
        return new TickQueue();
    }

    @Provides
    @Singleton
    static Scheduler scheduler(TickQueue tickQueue) {
        return new Scheduler(1, tickQueue);
    }

    @Provides
    @Singleton
    static UserCache userCache() {
        return new UserCache(FabricLoader.getInstance().getGameDir().resolve("usercache.json").toFile());
    }

    @Provides
    @Singleton
    static ToggleableConfig toggleableConfig() {
        // The mixin config plugin runs before the Dagger component exists and needs the same
        // instance, so this must return the existing static singleton.
        return ToggleableConfig.get();
    }

    @Provides
    @Singleton
    static AtomicReference<MinecraftServer> serverRef() {
        return new AtomicReference<>();
    }
}
