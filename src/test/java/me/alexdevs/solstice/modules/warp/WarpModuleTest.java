package me.alexdevs.solstice.modules.warp;

import me.alexdevs.solstice.MinecraftTestBootstrap;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.warp.data.WarpServerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrap.class)
public class WarpModuleTest {
    @TempDir
    Path tempDir;

    private WarpModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);

        var serverData = new ServerData();
        serverData.registerData(Solstice.ID.withPath("warp"), WarpServerData.class, WarpServerData::new);

        module = new WarpModule(
                new FakeConfigDataManager(),
                new LocaleManager(tempDir.resolve("locale.json")),
                serverData,
                playerData
        );
    }

    @Test
    void setGetAndDeleteWarp() {
        module.setWarp("spawn", location(1));

        assertTrue(module.getWarp("spawn").isPresent());
        assertEquals(1.0, module.getWarp("spawn").orElseThrow().getX(), 1e-9);

        assertTrue(module.deleteWarp("spawn"));
        assertFalse(module.deleteWarp("spawn"));
        assertTrue(module.getWarp("spawn").isEmpty());
    }

    @Test
    void getWarpNamesReturnsSnapshot() {
        module.setWarp("spawn", location(1));
        module.setWarp("shop", location(2));

        var names = module.getWarpNames();
        module.setWarp("nether", location(3));

        assertEquals(2, names.size());
        assertTrue(names.contains("spawn"));
        assertTrue(names.contains("shop"));
        assertFalse(names.contains("nether"));
    }

    private static ServerLocation location(double x) {
        return new ServerLocation(x, 64, 0, 0, 0, "minecraft:overworld");
    }
}
