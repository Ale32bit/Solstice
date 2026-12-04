package me.alexdevs.solstice.modules.helpOp;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.events.HelpOpCallback;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.helpOp.commands.HelpOpCommand;
import me.alexdevs.solstice.modules.helpOp.data.HelpOpLocale;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class HelpOpModule extends ModuleBase.Toggleable {
    public HelpOpModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("helpop"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(HelpOpLocale.MODULE);

        commands.add(new HelpOpCommand(this));
    }

    public void sendHelpOp(ServerPlayer source, Component requestMessage, String rawMessage) {
        var server = PlayerUtils.getLevel(source).getServer();
        server.sendSystemMessage(requestMessage);
        server.getPlayerList().getPlayers().forEach(player -> {
            if (Permissions.check(player, getPermissionNode("operator"), 1)) {
                player.sendSystemMessage(requestMessage);
            }
        });

        HelpOpCallback.EVENT.invoker().onHelpRequest(source, rawMessage);
    }
}
