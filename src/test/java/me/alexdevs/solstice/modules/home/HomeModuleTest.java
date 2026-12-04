package me.alexdevs.solstice.modules.home;

import me.alexdevs.solstice.MinecraftTestBootstrap;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.home.data.HomeConfig;
import me.alexdevs.solstice.modules.home.data.HomePlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrap.class)
public class HomeModuleTest {
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @TempDir
    Path tempDir;

    private HomeModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("home"), HomePlayerData.class, HomePlayerData::new);

        var configManager = new FakeConfigDataManager();
        configManager.put(HomeConfig.class, new HomeConfig());

        module = new HomeModule(
                configManager,
                new LocaleManager(tempDir.resolve("locale.json")),
                new ServerData(),
                playerData
        );
    }

    @Test
    void getMaxHomes_usesHighestAllowedGroup() {
        assertEquals(10, module.getMaxHomes(group -> true));
        assertEquals(5, module.getMaxHomes("default"::equals));
        assertEquals(Integer.MIN_VALUE, module.getMaxHomes(group -> false));
    }

    @Test
    void setHome_createsHome() {
        var result = module.setHome(PLAYER, "base", location(1), false, 5, false);

        assertEquals(HomeModule.SetHomeResult.SET, result);
        assertTrue(module.getHome(PLAYER, "base").isPresent());
        assertEquals(1.0, module.getHome(PLAYER, "base").orElseThrow().getX(), 1e-9);
    }

    @Test
    void setHome_existingHomeRequiresForce() {
        module.setHome(PLAYER, "base", location(1), false, 5, false);

        assertEquals(HomeModule.SetHomeResult.ALREADY_EXISTS,
                module.setHome(PLAYER, "base", location(2), false, 5, false));
        assertEquals(1.0, module.getHome(PLAYER, "base").orElseThrow().getX(), 1e-9);

        assertEquals(HomeModule.SetHomeResult.SET,
                module.setHome(PLAYER, "base", location(2), true, 5, false));
        assertEquals(2.0, module.getHome(PLAYER, "base").orElseThrow().getX(), 1e-9);
    }

    @Test
    void setHome_rejectsWhenLimitReached() {
        module.setHome(PLAYER, "one", location(1), false, 2, false);
        module.setHome(PLAYER, "two", location(2), false, 2, false);

        assertEquals(HomeModule.SetHomeResult.LIMIT_REACHED,
                module.setHome(PLAYER, "three", location(3), false, 2, false));
        assertFalse(module.getHome(PLAYER, "three").isPresent());
    }

    @Test
    void setHome_unlimitedBypassesLimit() {
        module.setHome(PLAYER, "one", location(1), false, 1, false);

        assertEquals(HomeModule.SetHomeResult.SET,
                module.setHome(PLAYER, "two", location(2), false, 1, true));
        assertTrue(module.getHome(PLAYER, "two").isPresent());
    }

    @Test
    void deleteHome_reportsWhetherHomeExisted() {
        module.setHome(PLAYER, "base", location(1), false, 5, false);

        assertTrue(module.deleteHome(PLAYER, "base"));
        assertFalse(module.deleteHome(PLAYER, "base"));
        assertTrue(module.getHome(PLAYER, "base").isEmpty());
    }

    @Test
    void getHomeNames_returnsSnapshot() {
        module.setHome(PLAYER, "base", location(1), false, 5, false);
        module.setHome(PLAYER, "farm", location(2), false, 5, false);

        var names = module.getHomeNames(PLAYER);
        module.setHome(PLAYER, "nether", location(3), false, 5, false);

        assertEquals(2, names.size());
        assertTrue(names.contains("base"));
        assertTrue(names.contains("farm"));
        assertFalse(names.contains("nether"));
    }

    private static ServerLocation location(double x) {
        return new ServerLocation(x, 64, 0, 0, 0, "minecraft:overworld");
    }
}
