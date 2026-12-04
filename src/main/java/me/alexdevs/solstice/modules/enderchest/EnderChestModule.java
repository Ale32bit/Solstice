package me.alexdevs.solstice.modules.enderchest;

import eu.pb4.sgui.api.gui.SimpleGui;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.enderchest.commands.EnderChestCommand;
import me.alexdevs.solstice.modules.enderchest.data.EnderChestLocale;
import me.alexdevs.solstice.modules.inventorySee.ImmutableSlot;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;

import java.util.Map;

public class EnderChestModule extends ModuleBase.Toggleable {
    

    public EnderChestModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("enderchest"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(EnderChestLocale.LOCALE);

        commands.add(new EnderChestCommand(this));
    }

    public void openSelf(ServerPlayer player) {
        player.awardStat(Stats.OPEN_ENDERCHEST);
        open(player, player.getEnderChestInventory(), Component.translatable("container.enderchest"), true, () -> {
        });
    }

    public void openOther(ServerPlayer viewer, ServerPlayer target, String targetName, boolean canEdit, boolean offline) {
        var title = locale().get("title", Map.of(
                "player", Component.nullToEmpty(targetName)
        ));

        open(viewer, target.getEnderChestInventory(), title, canEdit, () -> {
            if (offline) {
                PlayerUtils.saveOfflinePlayer(PlayerUtils.getLevel(viewer).getServer(), target);
            }
        });
    }

    private void open(ServerPlayer player, PlayerEnderChestContainer inventory, Component title, boolean canEdit, Runnable onClose) {
        var container = new SimpleGui(MenuType.GENERIC_9x3, player, false) {
            @Override
            //? if >= 1.21.11
            //public void onPlayerClose(boolean wasManual) {
            //? if < 1.21.11
            public void onClose() {
                onClose.run();
            }
        };

        for (var i = 0; i < inventory.getContainerSize(); i++) {
            Slot slot;
            if (canEdit) {
                slot = new Slot(inventory, i, 0, 0);
            } else {
                slot = new ImmutableSlot(inventory, i, 0, 0);
            }
            //? if >= 26.1
            //container.setSlot(i, slot);
            //? if < 26.1
            container.setSlotRedirect(i, slot);
        }

        container.setTitle(title);
        container.open();
    }
}
