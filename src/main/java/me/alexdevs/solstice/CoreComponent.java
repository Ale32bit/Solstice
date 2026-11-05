package me.alexdevs.solstice;


import dagger.Component;
import me.alexdevs.solstice.api.SolsticeServices;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.module.di.BuiltinsComponent;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.TickQueue;
import me.alexdevs.solstice.core.ToggleableConfig;
import me.alexdevs.solstice.core.UserCache;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;

import javax.inject.Singleton;
import java.util.concurrent.atomic.AtomicReference;

@Singleton
@Component(modules = CoreModule.class)
public interface CoreComponent extends SolsticeServices {
    /**
     * Global component instance. Static contexts (mixins, Brigadier types, text utilities) use
     * this through {@link SolsticeContext}; everything else receives dependencies by injection.
     */
    static CoreComponent get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static final CoreComponent INSTANCE = DaggerCoreComponent.create();
    }

    BuiltinsComponent builtins();

    AtomicReference<MinecraftServer> serverRef();

    Scheduler scheduler();
    TickQueue tickQueue();
    UserCache userCache();
    ToggleableConfig toggleableConfig();

    IConfigDataManager configManager();
    LocaleManager localeManager();
    ServerData serverData();
    PlayerDataManager playerData();
}
