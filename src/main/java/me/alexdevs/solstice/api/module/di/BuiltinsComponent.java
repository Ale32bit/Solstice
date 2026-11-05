package me.alexdevs.solstice.api.module.di;

import dagger.Subcomponent;
import me.alexdevs.solstice.core.coreModule.CoreModule;
import me.alexdevs.solstice.modules.admin.AdminModule;
import me.alexdevs.solstice.modules.afk.AfkModule;
import me.alexdevs.solstice.modules.announcement.AnnouncementModule;
import me.alexdevs.solstice.modules.restart.RestartModule;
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
import me.alexdevs.solstice.modules.sign.SignModule;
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
import me.alexdevs.solstice.modules.rtp.RTPModule;
import me.alexdevs.solstice.modules.seen.SeenModule;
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

import javax.inject.Singleton;

/**
 * Solstice-internal Dagger graph wiring every built-in module's constructor-injected
 * dependencies. Third-party {@code ModuleEntrypoint} providers stay on the existing
 * static-construction path — Dagger cannot reach across a Fabric mod's classloader
 * boundary, so this component only ever wires built-in modules.
 */
@BuiltinsScope
@Subcomponent(modules = BuiltinModule.class)
public interface BuiltinsComponent {
    CoreModule core();
    AdminModule admin();
    AfkModule afk();
    AnnouncementModule announcement();
    RestartModule restart();
    BackModule back();
    BanModule ban();
    BroadcastModule broadcast();
    CommandSpyModule commandspy();
    CooldownModule cooldown();
    CustomNameModule customname();
    EnderChestModule enderchest();
    ExperimentsModule experiments();
    ExtinguishModule extinguish();
    FeedModule feed();
    FlyModule fly();
    SignModule sign();
    GodModule god();
    HatModule hat();
    HealModule heal();
    HelpModule help();
    HelpOpModule helpop();
    HomeModule home();
    IgniteModule ignite();
    IgnoreModule ignore();
    InfoModule info();
    InventorySeeModule inventorysee();
    ItemModule item();
    JailModule jail();
    KickModule kick();
    KitModule kit();
    MailModule mail();
    MiscellaneousModule miscellaneous();
    MuteModule mute();
    NearModule near();
    NoteModule note();
    NotificationsModule notifications();
    PlaceholdersModule placeholders();
    PowerToolModule powertool();
    RTPModule rtp();
    SeenModule seen();
    SkullModule skull();
    SmiteModule smite();
    SpawnModule spawn();
    StaffChatModule staffchat();
    StylingModule styling();
    SudoModule sudo();
    SuicideModule suicide();
    TabListModule tablist();
    TeleportHereModule teleporthere();
    TeleportOfflineModule teleportoffline();
    TeleportPositionModule teleportposition();
    TeleportRequestModule teleportrequest();
    TellModule tell();
    TimeBarModule timebar();
    TrashModule trash();
    UtilitiesModule utilities();
    WarpModule warp();
}
