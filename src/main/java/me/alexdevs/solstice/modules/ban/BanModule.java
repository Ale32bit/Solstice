package me.alexdevs.solstice.modules.ban;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.ban.commands.BanCommand;
import me.alexdevs.solstice.modules.ban.commands.TempBanCommand;
import me.alexdevs.solstice.modules.ban.commands.UnbanCommand;
import me.alexdevs.solstice.modules.ban.data.BanLocale;
import me.alexdevs.solstice.modules.ban.formatters.BanMessageFormatter;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.utils.ProfileOrNameAndId;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.UserBanListEntry;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public class BanModule extends ModuleBase.Toggleable {
    public BanModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("ban"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(BanLocale.MODULE);

        commands.add(new BanCommand(this));
        commands.add(new TempBanCommand(this));
        commands.add(new UnbanCommand(this));
    }

    public List<BannedTarget> ban(MinecraftServer server, Collection<ProfileOrNameAndId> targets, String reason, Date expiry, String sourceName) {
        var banList = server.getPlayerList().getBans();
        var banned = new ArrayList<BannedTarget>();

        for (var profile : targets) {
            if (banList.isBanned(profile.getNameAndId())) {
                continue;
            }

            var entry = new UserBanListEntry(profile.getNameAndId(), null, sourceName, expiry, reason);
            banList.add(entry);
            banned.add(new BannedTarget(profile, entry));

            var player = server.getPlayerList().getPlayer(profile.getId());
            if (player != null) {
                player.connection.disconnect(BanMessageFormatter.format(server, profile, entry));
            }
        }

        return banned;
    }

    public String[] getBannedNames(MinecraftServer server) {
        return server.getPlayerList().getBans().getUserList();
    }

    public List<ProfileOrNameAndId> unban(MinecraftServer server, Collection<ProfileOrNameAndId> targets) {
        var banList = server.getPlayerList().getBans();
        var unbanned = new ArrayList<ProfileOrNameAndId>();

        for (var profile : targets) {
            if (banList.isBanned(profile.getNameAndId())) {
                banList.remove(profile.getNameAndId());
                unbanned.add(profile);
            }
        }

        return unbanned;
    }

    public static Date expiryDate(Date now, int seconds) {
        var calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.SECOND, seconds);
        return calendar.getTime();
    }

    public record BannedTarget(ProfileOrNameAndId profile, UserBanListEntry entry) {
    }
}
