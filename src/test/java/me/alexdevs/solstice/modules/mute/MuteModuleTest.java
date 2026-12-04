package me.alexdevs.solstice.modules.mute;

import me.alexdevs.solstice.MinecraftTestBootstrap;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.mute.data.MutePlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrap.class)
public class MuteModuleTest {
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @TempDir
    Path tempDir;

    private MuteModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("mute"), MutePlayerData.class, MutePlayerData::new);

        module = new MuteModule(
                new FakeConfigDataManager(),
                new LocaleManager(tempDir.resolve("locale.json")),
                new ServerData(),
                playerData
        );
    }

    @Test
    void mutePlayersSetsFlagAndExpiry() {
        var now = new Date(1000);

        module.mutePlayers(List.of(PLAYER), 60, now);

        var data = module.getPlayerData(PLAYER);
        assertTrue(data.muted);
        assertEquals(now.getTime() + 60_000, data.mutedUntil.getTime());
    }

    @Test
    void mutePlayersPermanentKeepsExistingExpiry() {
        module.mutePlayers(List.of(PLAYER), 60, new Date(0));
        module.mutePlayers(List.of(PLAYER), 0, new Date(1000));

        var data = module.getPlayerData(PLAYER);
        assertTrue(data.muted);
        assertEquals(60_000, data.mutedUntil.getTime());
    }

    @Test
    void unmutePlayersClearsFlagAndExpiry() {
        module.mutePlayers(List.of(PLAYER), 60, new Date(0));

        module.unmutePlayers(List.of(PLAYER));

        var data = module.getPlayerData(PLAYER);
        assertFalse(data.muted);
        assertNull(data.mutedUntil);
    }

    @Test
    void isMutedExpiresByDate() {
        var data = module.getPlayerData(PLAYER);
        data.muted = true;
        data.mutedUntil = new Date(1000);

        assertFalse(module.isMuted(PLAYER, new Date(2000)));
        assertFalse(data.muted);
        assertNull(data.mutedUntil);
    }
}
