package me.alexdevs.solstice;

import me.alexdevs.solstice.api.events.SolsticeEvents;
import me.alexdevs.solstice.api.events.WorldSaveCallback;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;
import me.alexdevs.solstice.core.Modules;
import me.alexdevs.solstice.integrations.ConnectorIntegration;
import me.alexdevs.solstice.integrations.LuckPermsIntegration;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class Solstice implements DedicatedServerModInitializer {
    public static final String MOD_ID = "solstice";
    public static final Logger LOGGER = LoggerFactory.getLogger(Solstice.class);
    public static final SolsticeIdentifier ID = SolsticeIdentifier.of(MOD_ID, "");

    private static Solstice INSTANCE;

    private final CoreComponent coreComponent = CoreComponent.get();
    private final Modules modules = new Modules(coreComponent.builtins());

    public Solstice() {
        INSTANCE = this;
    }

    public static Solstice getInstance() {
        return INSTANCE;
    }

    public CoreComponent getCoreComponent() {
        return coreComponent;
    }

    public Modules getModules() {
        return modules;
    }

    public static <T extends ModuleBase> T getModule(Class<T> type) {
        return getInstance().modules.getModule(type)
                .orElseThrow(() -> new IllegalStateException("Module not registered: " + type.getName()));
    }

    public static void nextTick(Runnable runnable) {
        getInstance().coreComponent.tickQueue().add(runnable);
    }

    @Override
    public void onInitializeServer() {
        var modMeta = FabricLoader.getInstance().getModContainer(MOD_ID).get().getMetadata();
        LOGGER.info("Initializing Solstice v{}...", modMeta.getVersion());

        ConnectorIntegration.register();
        LuckPermsIntegration.register(coreComponent.scheduler());


        modules.register();
        modules.initModules();

        coreComponent.toggleableConfig().save();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            coreComponent.serverRef().set(server);

            var path = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(MOD_ID);
            if (!path.toFile().exists()) {
                path.toFile().mkdirs();
            }

            var serverData = coreComponent.serverData();
            var playerData = coreComponent.playerData();

            serverData.setDataPath(path.resolve("server.json"));
            playerData.setDataPath(path.resolve("players"));

            serverData.loadData(false);
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> SolsticeEvents.READY.invoker().onReady(INSTANCE, server));

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> coreComponent.scheduler().shutdownNow());

        WorldSaveCallback.EVENT.register((server1, suppressLogs, flush, force) -> {
            coreComponent.serverData().save();
            coreComponent.playerData().saveAll();
        });

        ServerTickEvents.START_SERVER_TICK.register(server -> coreComponent.tickQueue().runAll());
    }
}
