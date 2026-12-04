package me.alexdevs.solstice.modules.item;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.item.commands.ItemLoreCommand;
import me.alexdevs.solstice.modules.item.commands.ItemNameCommand;
import me.alexdevs.solstice.modules.item.commands.MoreCommand;
import me.alexdevs.solstice.modules.item.commands.RepairCommand;
import me.alexdevs.solstice.modules.item.data.ItemLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.utils.ItemUtils;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class ItemModule extends ModuleBase.Toggleable {
    
    public ItemModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("item"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(ItemLocale.MODULE);

        commands.add(new ItemLoreCommand(this));
        commands.add(new ItemNameCommand(this));
        commands.add(new RepairCommand(this));
        commands.add(new MoreCommand(this));
    }

    public boolean more(ServerPlayer player) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return false;
        }

        item.setCount(item.getMaxStackSize());
        return true;
    }

    public RepairResult repair(ServerPlayer player) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return RepairResult.NO_ITEM;
        }

        if (!item.isDamageableItem()) {
            return RepairResult.NOT_REPAIRABLE;
        }

        if (!item.isDamaged()) {
            return RepairResult.ALREADY_REPAIRED;
        }

        // Removes the NBT tag altogether instead of just setting it to 0
        ItemUtils.removeDamage(item);
        return RepairResult.REPAIRED;
    }

    public boolean clearName(ServerPlayer player) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return false;
        }

        ItemUtils.removeCustomName(item);
        return true;
    }

    public boolean setName(ServerPlayer player, Component name) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return false;
        }

        ItemUtils.setCustomName(item, name);
        return true;
    }

    public boolean clearLore(ServerPlayer player) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return false;
        }

        ItemUtils.removeLore(item);
        return true;
    }

    public boolean setLore(ServerPlayer player, List<Component> lines) {
        var item = player.getMainHandItem();
        if (item.isEmpty()) {
            return false;
        }

        ItemUtils.setLore(item, lines);
        return true;
    }

    public enum RepairResult {
        NO_ITEM,
        NOT_REPAIRABLE,
        ALREADY_REPAIRED,
        REPAIRED
    }
}
