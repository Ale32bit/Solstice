package me.alexdevs.solstice.modules.ignore;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.ignore.data.IgnorePlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IgnoreModuleTest {
    private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID TARGET = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @TempDir
    Path tempDir;

    private IgnoreModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("ignore"), IgnorePlayerData.class, IgnorePlayerData::new);

        module = new IgnoreModule(
                new FakeConfigDataManager(),
                new LocaleManager(tempDir.resolve("locale.json")),
                new ServerData(),
                playerData
        );
    }

    @Test
    void toggleIgnoreAddsAndRemovesTarget() {
        assertEquals(IgnoreModule.IgnoreToggleResult.IGNORED, module.toggleIgnore(OWNER, TARGET));
        assertTrue(module.getIgnoredPlayers(OWNER).contains(TARGET));

        assertEquals(IgnoreModule.IgnoreToggleResult.UNIGNORED, module.toggleIgnore(OWNER, TARGET));
        assertFalse(module.getIgnoredPlayers(OWNER).contains(TARGET));
    }

    @Test
    void toggleIgnoreRejectsSelf() {
        assertEquals(IgnoreModule.IgnoreToggleResult.SELF, module.toggleIgnore(OWNER, OWNER));
        assertTrue(module.getIgnoredPlayers(OWNER).isEmpty());
    }

    @Test
    void getIgnoredPlayersReturnsSnapshot() {
        module.toggleIgnore(OWNER, TARGET);
        var snapshot = module.getIgnoredPlayers(OWNER);

        module.toggleIgnore(OWNER, UUID.fromString("00000000-0000-0000-0000-000000000003"));

        assertEquals(1, snapshot.size());
    }
}
