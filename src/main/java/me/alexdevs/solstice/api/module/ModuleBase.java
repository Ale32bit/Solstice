package me.alexdevs.solstice.api.module;

import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.core.ToggleableConfig;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.Locale;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;

import java.util.*;
import java.util.function.Supplier;

public abstract class ModuleBase implements Comparable<ModuleBase> {
    protected final SolsticeIdentifier id;
    protected final List<ModCommand<?>> commands = new ArrayList<>();
    protected Class<?> configClass = null;
    protected Class<?> playerDataClass = null;
    protected Class<?> serverDataClass = null;

    private final IConfigDataManager configManager;
    private final LocaleManager localeManager;
    private final ServerData serverData;
    private final PlayerDataManager playerData;

    public ModuleBase(SolsticeIdentifier id, IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        this.id = id;
        this.configManager = configManager;
        this.localeManager = localeManager;
        this.serverData = serverData;
        this.playerData = playerData;
    }

    protected ServerData serverData() {
        return serverData;
    }

    protected PlayerDataManager playerData() {
        return playerData;
    }

    protected IConfigDataManager configManager() {
        return configManager;
    }

    protected LocaleManager localeManager() {
        return localeManager;
    }

    /**
     * This method is called when Solstice is ready to initialize modules.
     * <p>
     * If the module is a {@linkplain Toggleable}, it will check if it is enabled before calling it.
     */
    public abstract void init();

    public Collection<? extends ModCommand<?>> getCommands() {
        return commands;
    }

    public SolsticeIdentifier getId() {
        return id;
    }

    public String getPermissionNode() {
        return id.getNamespace() + "." + id.getPath();
    }

    public String getPermissionNode(String sub) {
        return getPermissionNode() + "." + sub;
    }

    public Locale locale() {
        return localeManager.getLocale(id);
    }

    public <T> void registerConfig(Class<T> clazz, Supplier<T> creator) {
        configManager.registerData(this.id, clazz, creator);
    }

    public <T> void registerPlayerData(Class<T> clazz, Supplier<T> creator) {
        playerData.registerData(this.id, clazz, creator);
    }

    public <T> void registerServerData(Class<T> clazz, Supplier<T> creator) {
        serverData.registerData(this.id, clazz, creator);
    }

    public void registerLocale(Map<String, String> map) {
        localeManager.registerModule(this.id, map);
    }

    public void registerSharedLocale(Map<String, String> map) {
        localeManager.registerShared(map);
    }

    @Override
    public String toString() {
        return "Module [" + id + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ModuleBase that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public int compareTo(ModuleBase o) {
        return id.compareTo(o.id);
    }

    public static abstract class Toggleable extends ModuleBase {
        public Toggleable(SolsticeIdentifier id, IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
            super(id, configManager, localeManager, serverData, playerData);
        }

        public boolean isEnabled() {
            return ToggleableConfig.get().isEnabled(this.id.toString());
        }
    }
}
