package me.alexdevs.solstice.modules.utilities;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.utilities.commands.*;
import me.alexdevs.solstice.modules.utilities.virtualScreenHandlers.*;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class UtilitiesModule extends ModuleBase.Toggleable {
    public UtilitiesModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("utilities"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new AnvilCommand(this));
        commands.add(new CartographyCommand(this));
        commands.add(new GrindstoneCommand(this));
        commands.add(new LoomCommand(this));
        commands.add(new SmithingCommand(this));
        commands.add(new StonecutterCommand(this));
        commands.add(new WorkbenchCommand(this));
    }

    public void openAnvil(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualAnvilScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.repair"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_ANVIL);
    }

    public void openCartography(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualCartographyTableScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.cartography_table"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_CARTOGRAPHY_TABLE);
    }

    public void openGrindstone(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualGrindstoneScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.grindstone_title"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_GRINDSTONE);
    }

    public void openLoom(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualLoomScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.loom"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_LOOM);
    }

    public void openSmithing(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualSmithingScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.upgrade"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
    }

    public void openStonecutter(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualStonecutterScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.stonecutter"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_STONECUTTER);
    }

    public void openWorkbench(ServerPlayer player) {
        var screen = new SimpleMenuProvider(
                (syncId, inventory, p) ->
                        new VirtualCraftingScreenHandler(syncId, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.crafting"));
        player.openMenu(screen);
        player.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
    }
}
