package me.alexdevs.solstice.api;

import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.UserCache;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;

import java.util.concurrent.atomic.AtomicReference;

/**
 * The set of Solstice services that third-party modules may depend on.
 *
 * <p>Built-in modules receive these through Dagger. Third-party modules cannot be reached by
 * the built-in component because Fabric loads them across a mod classloader boundary, so their
 * providers receive this interface instead (see {@link me.alexdevs.solstice.api.module.ModuleRegistry}).</p>
 */
public interface SolsticeServices {
    IConfigDataManager configManager();

    LocaleManager localeManager();

    ServerData serverData();

    PlayerDataManager playerData();

    AtomicReference<MinecraftServer> serverRef();

    Scheduler scheduler();

    UserCache userCache();
}
