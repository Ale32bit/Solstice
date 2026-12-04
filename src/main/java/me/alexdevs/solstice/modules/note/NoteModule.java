package me.alexdevs.solstice.modules.note;

import eu.pb4.placeholders.api.PlaceholderContext;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.text.Components;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.note.commands.NotesCommand;
import me.alexdevs.solstice.modules.note.data.Note;
import me.alexdevs.solstice.modules.note.data.NoteConfig;
import me.alexdevs.solstice.modules.note.data.NoteLocale;
import me.alexdevs.solstice.modules.note.data.NotePlayerData;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
public class NoteModule extends ModuleBase.Toggleable {
    

    public NoteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("note"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(NoteConfig.class, NoteConfig::new);
        registerLocale(NoteLocale.MODULE);
        registerPlayerData(NotePlayerData.class, NotePlayerData::new);

        commands.add(new NotesCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var config = configManager().getData(NoteConfig.class);
            if (!config.showLogin)
                return;

            var player = handler.getPlayer();
            var notes = getNotes(player.getUUID());

            if (notes.isEmpty())
                return;

            var context = PlaceholderContext.of(player);

            var checkButton = Components.button(
                    locale().raw("checkButton"),
                    locale().raw("hoverCheck"),
                    "/notes " + PlayerUtils.getName(player.getGameProfile())
            );
            final var text = locale().get("loginInfo", context, Map.of(
                    "user", Component.nullToEmpty(PlayerUtils.getName(player.getGameProfile())),
                    "notes", Component.nullToEmpty(String.valueOf(notes.size())),
                    "checkButton", checkButton
            ));

            Solstice.nextTick(() ->
                    server.getPlayerList().getPlayers().forEach(pl -> {
                        if (Permissions.check(pl, getPermissionNode("showonlogin"), 2)) {
                            pl.sendSystemMessage(text);
                        }
                    }));
        });
    }

    public NotePlayerData getData(UUID uuid) {
        return playerData().get(uuid).getData(NotePlayerData.class);
    }

    public List<Note> getNotes(UUID uuid) {
        return List.copyOf(getData(uuid).notes);
    }

    public Optional<Note> getNote(UUID uuid, int index) {
        var notes = getData(uuid).notes;
        if (index < 0 || index >= notes.size()) {
            return Optional.empty();
        }
        return Optional.of(notes.get(index));
    }

    public Note addNote(UUID uuid, String message, UUID operator) {
        var note = new Note(message, operator);
        getData(uuid).notes.add(note);
        return note;
    }

    public boolean deleteNote(UUID uuid, int index) {
        var notes = getData(uuid).notes;
        if (index < 0 || index >= notes.size()) {
            return false;
        }
        notes.remove(index);
        return true;
    }

    public void clearNotes(UUID uuid) {
        getData(uuid).notes.clear();
    }

    public void notifyStaff(MinecraftServer server, Component text) {
        server.getPlayerList().getPlayers().forEach(player -> {
            if (Permissions.check(player, getPermissionNode("notify"), 2)) {
                player.sendSystemMessage(text);
            }
        });
    }
}
