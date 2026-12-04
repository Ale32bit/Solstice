package me.alexdevs.solstice.modules.jail;

import me.alexdevs.solstice.MinecraftTestBootstrap;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.TickQueue;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.jail.data.JailPlayerData;
import me.alexdevs.solstice.modules.jail.data.JailServerData;
import me.alexdevs.solstice.modules.spawn.SpawnModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrap.class)
public class JailModuleTest {
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID OPERATOR = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @TempDir
    Path tempDir;

    private JailModule module;
    private Scheduler scheduler;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("jail"), JailPlayerData.class, JailPlayerData::new);

        var serverData = new ServerData();
        serverData.registerData(Solstice.ID.withPath("jail"), JailServerData.class, JailServerData::new);

        var configManager = new FakeConfigDataManager();
        var localeManager = new LocaleManager(tempDir.resolve("locale.json"));
        var serverRef = new AtomicReference<net.minecraft.server.MinecraftServer>();
        var spawnModule = new SpawnModule(configManager, localeManager, serverData, playerData, serverRef);
        scheduler = new Scheduler(1, new TickQueue());

        module = new JailModule(
                configManager,
                localeManager,
                serverData,
                playerData,
                spawnModule,
                serverRef,
                scheduler
        );
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdownNow();
    }

    @Test
    void createAndDeleteJail() {
        assertTrue(module.createJail("main", location(1)));
        assertFalse(module.createJail("main", location(2)));
        assertTrue(module.getJail("main").isPresent());

        assertTrue(module.deleteJail("main"));
        assertFalse(module.deleteJail("main"));
        assertTrue(module.getJail("main").isEmpty());
    }

    @Test
    void jailPlayerRecordsAssignment() {
        module.createJail("main", location(1));
        var previous = location(2);

        assertEquals(JailModule.JailResult.JAILED,
                module.jailPlayer(PLAYER, "main", 60, "reason", OPERATOR, previous));

        var data = module.getPlayer(PLAYER);
        assertTrue(data.jailed);
        assertEquals("main", data.jailName);
        assertEquals(60, data.jailTime);
        assertEquals("reason", data.jailReason);
        assertEquals(OPERATOR, data.jailedBy);
        assertEquals(previous, data.previousLocation);
    }

    @Test
    void jailPlayerRejectsAlreadyJailedAndUnknownJail() {
        module.createJail("main", location(1));

        assertEquals(JailModule.JailResult.JAIL_NOT_FOUND,
                module.jailPlayer(PLAYER, "missing", 0, null, OPERATOR, null));

        assertEquals(JailModule.JailResult.JAILED,
                module.jailPlayer(PLAYER, "main", 0, null, OPERATOR, null));
        assertEquals(JailModule.JailResult.ALREADY_JAILED,
                module.jailPlayer(PLAYER, "main", 0, null, OPERATOR, null));
    }

    @Test
    void getJailNamesReturnsSnapshot() {
        module.createJail("main", location(1));
        module.createJail("other", location(2));

        var names = module.getJailNames();
        module.createJail("third", location(3));

        assertEquals(2, names.size());
        assertTrue(names.contains("main"));
        assertTrue(names.contains("other"));
        assertFalse(names.contains("third"));
    }

    private static ServerLocation location(double x) {
        return new ServerLocation(x, 64, 0, 0, 0, "minecraft:overworld");
    }
}
