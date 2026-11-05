package me.alexdevs.solstice.modules.staffChat;

import eu.pb4.placeholders.api.node.TextNode;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.text.parser.MarkdownParser;
import me.alexdevs.solstice.modules.staffChat.commands.StaffChatCommand;
import me.alexdevs.solstice.modules.staffChat.data.StaffChatLocale;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.Component;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
public class StaffChatModule extends ModuleBase.Toggleable {

    private final ConcurrentHashMap<UUID, Boolean> stickyStaffChat = new ConcurrentHashMap<>();
    private final AtomicReference<MinecraftServer> serverRef;

    public StaffChatModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        super(Solstice.ID.withPath("staffchat"), configManager, localeManager, serverData, playerData);
        this.serverRef = serverRef;
    }

    @Override
    public void init() {
        registerLocale(StaffChatLocale.MODULE);

        commands.add(new StaffChatCommand(this));

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, player, pars) -> {
            if (stickyStaffChat.getOrDefault(player.getUUID(), false)
                    && canUseStaffChat(player)) {

                sendStaffChatMessage(player.getDisplayName(), message.decoratedContent());

                return false;
            }
            return true;
        });
    }

    public boolean canUseStaffChat(ServerPlayer player) {
        return Permissions.check(player, getPermissionNode("base"), 1);
    }

    public void sendStaffChatMessage(Component sourceName, final Component message) {
        //? if >= 26.1
        //var formattedMessage = MarkdownParser.defaultParser.parseNode(TextNode.convert(message)).toComponent();
        //? if < 26.1
        var formattedMessage = MarkdownParser.defaultParser.parseNode(TextNode.convert(message)).toText();


        var text = locale().get("message", Map.of(
                "name", sourceName,
                "message", formattedMessage
        ));

        var server = serverRef.get();
        server.sendSystemMessage(text);
        server.getPlayerList().getPlayers().forEach(player -> {
            if (canUseStaffChat(player)) {
                //? if >= 26.1
                //player.sendSystemMessage(text, false);
                //? if < 26.1
                player.displayClientMessage(text, false);
            }
        });
    }

    public boolean toggleStaffChat(UUID uuid) {
        var val = !stickyStaffChat.getOrDefault(uuid, false);
        stickyStaffChat.put(uuid, val);
        return val;
    }
}
