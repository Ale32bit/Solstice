package me.alexdevs.solstice.modules.powertool;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.powertool.data.PowerToolPlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PowerToolModuleTest {
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String ITEM = "minecraft:stick";

    @TempDir
    Path tempDir;

    private PowerToolModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("powertool"), PowerToolPlayerData.class, PowerToolPlayerData::new);

        module = new PowerToolModule(
                new FakeConfigDataManager(),
                new LocaleManager(tempDir.resolve("locale.json")),
                new ServerData(),
                playerData
        );
    }

    @Test
    void setActionStoresCommandForItemAndAction() {
        module.setAction(PLAYER, ITEM, Action.USE, "say hi");

        assertEquals("say hi", module.getActions(PLAYER, ITEM).get(Action.USE));
    }

    @Test
    void clearActionReportsWhetherItemWasConfigured() {
        module.setAction(PLAYER, ITEM, Action.USE, "say hi");

        assertTrue(module.clearAction(PLAYER, ITEM, Action.USE));
        assertFalse(module.getActions(PLAYER, ITEM).containsKey(Action.USE));
        assertFalse(module.clearAction(PLAYER, "minecraft:stone", Action.USE));
    }

    @Test
    void clearItemRemovesAllActions() {
        module.setAction(PLAYER, ITEM, Action.USE, "say hi");
        module.setAction(PLAYER, ITEM, Action.ATTACK_BLOCK, "say block");

        module.clearItem(PLAYER, ITEM);

        assertTrue(module.getActions(PLAYER, ITEM).isEmpty());
    }
}
