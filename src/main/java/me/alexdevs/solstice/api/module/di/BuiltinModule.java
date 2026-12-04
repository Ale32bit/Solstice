package me.alexdevs.solstice.api.module.di;

import dagger.Module;
import dagger.Provides;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.admin.AdminModule;
import me.alexdevs.solstice.modules.afk.AfkModule;
import me.alexdevs.solstice.modules.announcement.AnnouncementModule;
import me.alexdevs.solstice.modules.back.BackModule;
import me.alexdevs.solstice.modules.ban.BanModule;
import me.alexdevs.solstice.modules.broadcast.BroadcastModule;
import me.alexdevs.solstice.modules.commandSpy.CommandSpyModule;
import me.alexdevs.solstice.modules.cooldown.CooldownModule;
import me.alexdevs.solstice.modules.customName.CustomNameModule;
import me.alexdevs.solstice.modules.enderchest.EnderChestModule;
import me.alexdevs.solstice.modules.experiments.ExperimentsModule;
import me.alexdevs.solstice.modules.extinguish.ExtinguishModule;
import me.alexdevs.solstice.modules.feed.FeedModule;
import me.alexdevs.solstice.modules.fly.FlyModule;
import me.alexdevs.solstice.modules.god.GodModule;
import me.alexdevs.solstice.modules.hat.HatModule;
import me.alexdevs.solstice.modules.heal.HealModule;
import me.alexdevs.solstice.modules.help.HelpModule;
import me.alexdevs.solstice.modules.helpOp.HelpOpModule;
import me.alexdevs.solstice.modules.home.HomeModule;
import me.alexdevs.solstice.modules.ignite.IgniteModule;
import me.alexdevs.solstice.modules.ignore.IgnoreModule;
import me.alexdevs.solstice.modules.info.InfoModule;
import me.alexdevs.solstice.modules.inventorySee.InventorySeeModule;
import me.alexdevs.solstice.modules.item.ItemModule;
import me.alexdevs.solstice.modules.jail.JailModule;
import me.alexdevs.solstice.modules.kick.KickModule;
import me.alexdevs.solstice.modules.kit.KitModule;
import me.alexdevs.solstice.modules.mail.MailModule;
import me.alexdevs.solstice.modules.miscellaneous.MiscellaneousModule;
import me.alexdevs.solstice.modules.mute.MuteModule;
import me.alexdevs.solstice.modules.near.NearModule;
import me.alexdevs.solstice.modules.note.NoteModule;
import me.alexdevs.solstice.modules.notifications.NotificationsModule;
import me.alexdevs.solstice.modules.placeholders.PlaceholdersModule;
import me.alexdevs.solstice.modules.powertool.PowerToolModule;
import me.alexdevs.solstice.modules.restart.RestartModule;
import me.alexdevs.solstice.modules.rtp.RTPModule;
import me.alexdevs.solstice.modules.seen.SeenModule;
import me.alexdevs.solstice.modules.sign.SignModule;
import me.alexdevs.solstice.modules.skull.SkullModule;
import me.alexdevs.solstice.modules.smite.SmiteModule;
import me.alexdevs.solstice.modules.spawn.SpawnModule;
import me.alexdevs.solstice.modules.staffChat.StaffChatModule;
import me.alexdevs.solstice.modules.styling.StylingModule;
import me.alexdevs.solstice.modules.sudo.SudoModule;
import me.alexdevs.solstice.modules.suicide.SuicideModule;
import me.alexdevs.solstice.modules.tablist.TabListModule;
import me.alexdevs.solstice.modules.teleportHere.TeleportHereModule;
import me.alexdevs.solstice.modules.teleportOffline.TeleportOfflineModule;
import me.alexdevs.solstice.modules.teleportPosition.TeleportPositionModule;
import me.alexdevs.solstice.modules.teleportRequest.TeleportRequestModule;
import me.alexdevs.solstice.modules.tell.TellModule;
import me.alexdevs.solstice.modules.timeBar.TimeBarModule;
import me.alexdevs.solstice.modules.trash.TrashModule;
import me.alexdevs.solstice.modules.utilities.UtilitiesModule;
import me.alexdevs.solstice.modules.warp.WarpModule;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.core.UserCache;
import me.alexdevs.solstice.core.coreModule.CoreModule;
import net.minecraft.server.MinecraftServer;

import javax.inject.Singleton;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Dagger module for Solstice bundled modules
 */
@Module
public class BuiltinModule {
    @Provides
    @BuiltinsScope
    static CoreModule core(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler, UserCache userCache) {
        return new CoreModule(configManager, localeManager, serverData, playerData, serverRef, scheduler, userCache);
    }
    @Provides
    @BuiltinsScope
    static AdminModule admin(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new AdminModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static AfkModule afk(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler, UserCache userCache) {
        return new AfkModule(configManager, localeManager, serverData, playerData, serverRef, scheduler, userCache);
    }
    @Provides
    @BuiltinsScope
    static AnnouncementModule announcement(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        return new AnnouncementModule(configManager, localeManager, serverData, playerData, serverRef, scheduler);
    }
    @Provides
    @BuiltinsScope
    static RestartModule restart(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, TimeBarModule timeBarModule, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        return new RestartModule(configManager, localeManager, serverData, playerData, timeBarModule, serverRef, scheduler);
    }
    @Provides
    @BuiltinsScope
    static BackModule back(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        return new BackModule(configManager, localeManager, serverData, playerData, serverRef, scheduler);
    }
    @Provides
    @BuiltinsScope
    static BanModule ban(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new BanModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static BroadcastModule broadcast(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        return new BroadcastModule(configManager, localeManager, serverData, playerData, serverRef);
    }
    @Provides
    @BuiltinsScope
    static CommandSpyModule commandspy(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new CommandSpyModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static CooldownModule cooldown(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, Scheduler scheduler) {
        return new CooldownModule(configManager, localeManager, serverData, playerData, scheduler);
    }
    @Provides
    @BuiltinsScope
    static CustomNameModule customname(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new CustomNameModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static EnderChestModule enderchest(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new EnderChestModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static ExperimentsModule experiments(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, Scheduler scheduler) {
        return new ExperimentsModule(configManager, localeManager, serverData, playerData, scheduler);
    }
    @Provides
    @BuiltinsScope
    static ExtinguishModule extinguish(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new ExtinguishModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static FeedModule feed(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new FeedModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static FlyModule fly(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new FlyModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SignModule sign(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SignModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static GodModule god(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new GodModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static HatModule hat(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new HatModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static HealModule heal(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new HealModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static HelpModule help(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new HelpModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static HelpOpModule helpop(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new HelpOpModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static HomeModule home(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new HomeModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static IgniteModule ignite(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new IgniteModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static IgnoreModule ignore(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new IgnoreModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static InfoModule info(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new InfoModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static InventorySeeModule inventorysee(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new InventorySeeModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static ItemModule item(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new ItemModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static JailModule jail(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, SpawnModule spawnModule, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        return new JailModule(configManager, localeManager, serverData, playerData, spawnModule, serverRef, scheduler);
    }
    @Provides
    @BuiltinsScope
    static KickModule kick(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new KickModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static KitModule kit(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new KitModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static MailModule mail(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, IgnoreModule ignoreModule, Scheduler scheduler) {
        return new MailModule(configManager, localeManager, serverData, playerData, ignoreModule, scheduler);
    }
    @Provides
    @BuiltinsScope
    static MiscellaneousModule miscellaneous(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new MiscellaneousModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static MuteModule mute(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new MuteModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static NearModule near(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new NearModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static NoteModule note(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new NoteModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static NotificationsModule notifications(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AfkModule afkModule) {
        return new NotificationsModule(configManager, localeManager, serverData, playerData, afkModule);
    }
    @Provides
    @BuiltinsScope
    static PlaceholdersModule placeholders(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new PlaceholdersModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static PowerToolModule powertool(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new PowerToolModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static RTPModule rtp(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new RTPModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SeenModule seen(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SeenModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SkullModule skull(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SkullModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SmiteModule smite(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SmiteModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SpawnModule spawn(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        return new SpawnModule(configManager, localeManager, serverData, playerData, serverRef);
    }
    @Provides
    @BuiltinsScope
    static StaffChatModule staffchat(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        return new StaffChatModule(configManager, localeManager, serverData, playerData, serverRef);
    }
    @Provides
    @BuiltinsScope
    static StylingModule styling(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        return new StylingModule(configManager, localeManager, serverData, playerData, serverRef);
    }
    @Provides
    @BuiltinsScope
    static SudoModule sudo(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SudoModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static SuicideModule suicide(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new SuicideModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static TabListModule tablist(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, Scheduler scheduler) {
        return new TabListModule(configManager, localeManager, serverData, playerData, scheduler);
    }
    @Provides
    @BuiltinsScope
    static TeleportHereModule teleporthere(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new TeleportHereModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static TeleportOfflineModule teleportoffline(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new TeleportOfflineModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static TeleportPositionModule teleportposition(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new TeleportPositionModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static TeleportRequestModule teleportrequest(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, IgnoreModule ignoreModule, Scheduler scheduler) {
        return new TeleportRequestModule(configManager, localeManager, serverData, playerData, ignoreModule, scheduler);
    }
    @Provides
    @BuiltinsScope
    static TellModule tell(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, IgnoreModule ignoreModule) {
        return new TellModule(configManager, localeManager, serverData, playerData, ignoreModule);
    }
    @Provides
    @BuiltinsScope
    static TimeBarModule timebar(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef, Scheduler scheduler) {
        return new TimeBarModule(configManager, localeManager, serverData, playerData, serverRef, scheduler);
    }
    @Provides
    @BuiltinsScope
    static TrashModule trash(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new TrashModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static UtilitiesModule utilities(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new UtilitiesModule(configManager, localeManager, serverData, playerData);
    }
    @Provides
    @BuiltinsScope
    static WarpModule warp(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        return new WarpModule(configManager, localeManager, serverData, playerData);
    }
}
