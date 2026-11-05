package me.alexdevs.solstice.modules.sign;

import me.alexdevs.solstice.Solstice;

import eu.pb4.placeholders.api.parsers.LegacyFormattingParser;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignText;
import java.util.List;

public class SignModule extends ModuleBase.Toggleable {

    public SignModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("sign"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
    }

    public static SignText formatSign(List<FilteredText> messages, SignText text) {
        //? if >= 26.3
        //SignText.Mutable mutableText = text.asMutable();

        for (var i = 0; i < messages.size(); i++) {
            var message = messages.get(i);
            var line = message.raw();
            //? if >= 26.3
            //mutableText.setLine(i,LegacyFormattingParser.ALL.parseNode(line).toComponent());
            //? if = 26.2
            //text = text.setMessage(i, LegacyFormattingParser.ALL.parseNode(line).toComponent());
            //? if < 26.2
            text = text.setMessage(i, LegacyFormattingParser.ALL.parseNode(line).toText());
        }
        //? if >= 26.3
        //return mutableText.asImmutable();
        //? if < 26.3
        return text;
    }

    public boolean canFormatSign(Player player) {
        return Permissions.check(player, getPermissionNode("format"), 2);
    }
}
