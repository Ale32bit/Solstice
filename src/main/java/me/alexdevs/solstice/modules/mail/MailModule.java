package me.alexdevs.solstice.modules.mail;

import eu.pb4.placeholders.api.PlaceholderContext;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.modules.mail.data.PlayerMail;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.ignore.IgnoreModule;
import me.alexdevs.solstice.modules.mail.commands.MailCommand;
import me.alexdevs.solstice.modules.mail.data.MailLocale;
import me.alexdevs.solstice.modules.mail.data.MailPlayerData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
public class MailModule extends ModuleBase.Toggleable {
    private final IgnoreModule ignoreModule;
    private final Scheduler scheduler;

    public MailModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, IgnoreModule ignoreModule, Scheduler scheduler) {
        super(Solstice.ID.withPath("mail"), configManager, localeManager, serverData, playerData);
        this.ignoreModule = ignoreModule;
        this.scheduler = scheduler;
    }

    @Override
    public void init() {
        registerLocale(MailLocale.MODULE);
        registerPlayerData(MailPlayerData.class, MailPlayerData::new);

        commands.add(new MailCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            var playerContext = PlaceholderContext.of(player);

            scheduler.schedule(() -> {
                if (!getMailData(player.getUUID()).mails.isEmpty()) {
                    player.sendSystemMessage(locale().get("mailPending", playerContext));
                }
            }, 1, TimeUnit.SECONDS);
        });
    }

    public IgnoreModule getIgnoreModule() {
        return ignoreModule;
    }

    public boolean sendMail(UUID playerUuid, PlayerMail mail) {
        var playerData = ignoreModule.getPlayerData(playerUuid);
        if (playerData.ignoredPlayers.contains(mail.sender)) {
            return false;
        }
        getMailData(playerUuid).mails.add(mail);
        return true;
    }

    public List<PlayerMail> getMailList(UUID playerUuid) {
        return getMailData(playerUuid).mails.stream().toList();
    }

    public Optional<PlayerMail> getMail(UUID playerUuid, int index) {
        var mails = getMailData(playerUuid).mails;
        if (index < 0 || index >= mails.size()) {
            return Optional.empty();
        }
        return Optional.of(mails.get(index));
    }

    public boolean notifyRecipient(MinecraftServer server, ServerPlayer sender, UUID recipientId) {
        var recipient = server.getPlayerList().getPlayer(recipientId);
        if (recipient == null) {
            return true;
        }

        if (ignoreModule.isIgnoring(recipient, sender)) {
            return false;
        }

        recipient.sendSystemMessage(locale().get("mailReceived", PlaceholderContext.of(recipient)));
        return true;
    }

    public boolean deleteMail(UUID playerUuid, int index) {
        var mailData = getMailData(playerUuid);
        if (index < 0 || index >= mailData.mails.size()) {
            return false;
        }
        mailData.mails.remove(index);
        return true;
    }

    public void clearAllMail(UUID playerUuid) {
        getMailData(playerUuid).mails.clear();
    }

    public MailPlayerData getMailData(UUID playerUuid) {
        return playerData().get(playerUuid).getData(MailPlayerData.class);
    }
}
