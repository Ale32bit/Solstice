package me.alexdevs.solstice.modules.note;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.FakeConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.note.data.NoteConfig;
import me.alexdevs.solstice.modules.note.data.NotePlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NoteModuleTest {
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID OPERATOR = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @TempDir
    Path tempDir;

    private NoteModule module;

    @BeforeEach
    void setUp() {
        var playerData = new PlayerDataManager();
        playerData.setDataPath(tempDir);
        playerData.registerData(Solstice.ID.withPath("note"), NotePlayerData.class, NotePlayerData::new);

        var configManager = new FakeConfigDataManager();
        configManager.put(NoteConfig.class, new NoteConfig());

        module = new NoteModule(
                configManager,
                new LocaleManager(tempDir.resolve("locale.json")),
                new ServerData(),
                playerData
        );
    }

    @Test
    void addNote_appendsAndRecordsOperator() {
        module.addNote(PLAYER, "first", OPERATOR);
        module.addNote(PLAYER, "second", OPERATOR);

        var notes = module.getNotes(PLAYER);
        assertEquals(2, notes.size());
        assertEquals("first", notes.get(0).note);
        assertEquals("second", notes.get(1).note);
        assertEquals(OPERATOR, notes.get(0).createdBy);
    }

    @Test
    void getNote_checksBounds() {
        module.addNote(PLAYER, "first", OPERATOR);

        assertTrue(module.getNote(PLAYER, 0).isPresent());
        assertTrue(module.getNote(PLAYER, -1).isEmpty());
        assertTrue(module.getNote(PLAYER, 1).isEmpty());
    }

    @Test
    void deleteNote_checksBoundsAndRemoves() {
        module.addNote(PLAYER, "first", OPERATOR);
        module.addNote(PLAYER, "second", OPERATOR);

        assertTrue(module.deleteNote(PLAYER, 0));
        assertEquals(1, module.getNotes(PLAYER).size());
        assertEquals("second", module.getNotes(PLAYER).get(0).note);

        assertFalse(module.deleteNote(PLAYER, 5));
        assertFalse(module.deleteNote(PLAYER, -1));
    }

    @Test
    void clearNotes_removesAll() {
        module.addNote(PLAYER, "first", OPERATOR);
        module.addNote(PLAYER, "second", OPERATOR);

        module.clearNotes(PLAYER);

        assertTrue(module.getNotes(PLAYER).isEmpty());
    }

    @Test
    void getNotes_returnsImmutableSnapshot() {
        module.addNote(PLAYER, "first", OPERATOR);
        var notes = module.getNotes(PLAYER);

        assertThrows(UnsupportedOperationException.class, () -> notes.add(null));

        module.addNote(PLAYER, "second", OPERATOR);
        assertEquals(1, notes.size());
    }
}
