package me.alexdevs.solstice.modules.inventorySee;

import dev.emi.trinkets.api.TrinketsApi;
import eu.pb4.sgui.api.gui.SimpleGui;
import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.ItemUtils;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.integrations.TrinketsIntegration;
import me.alexdevs.solstice.modules.inventorySee.commands.InventorySeeCommand;
import me.alexdevs.solstice.modules.inventorySee.data.InventorySeeLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class InventorySeeModule extends ModuleBase.Toggleable {
    private static final LinkedHashMap<Integer, MenuType<ChestMenu>> INV_SIZES = new LinkedHashMap<>();

    static {
        INV_SIZES.put(9, MenuType.GENERIC_9x1);
        INV_SIZES.put(18, MenuType.GENERIC_9x2);
        INV_SIZES.put(27, MenuType.GENERIC_9x3);
        INV_SIZES.put(36, MenuType.GENERIC_9x4);
        INV_SIZES.put(45, MenuType.GENERIC_9x5);
        INV_SIZES.put(54, MenuType.GENERIC_9x6);
    }

    

    public InventorySeeModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("inventorysee"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(InventorySeeLocale.MODULE);

        commands.add(new InventorySeeCommand(this));
    }

    public void openInventory(ServerPlayer viewer, ServerPlayer target, boolean canEdit, boolean offline) {
        var targetInventory = target.getInventory();
        var container = new SimpleGui(MenuType.GENERIC_9x5, viewer, false) {
            @Override
            //? if >= 1.21.11
            //public void onPlayerClose(boolean wasManual) {
            //? if < 1.21.11
            public void onClose() {
                if (offline) {
                    PlayerUtils.saveOfflinePlayer(PlayerUtils.getLevel(viewer).getServer(), target);
                }
            }
        };

        for (var i = 0; i < targetInventory.getContainerSize(); i++) {
            Slot slot;
            if (canEdit) {
                slot = new Slot(targetInventory, i, 0, 0);
            } else {
                slot = new ImmutableSlot(targetInventory, i, 0, 0);
            }
            //? if >= 26.1
            //container.setSlot(i, slot);
            //? if < 26.1
            container.setSlotRedirect(i, slot);
        }

        var barrier = createBarrierItem();
        for (var i = targetInventory.getContainerSize(); i < container.getSize(); i++) {
            container.setSlot(i, barrier);
        }

        container.setTitle(target.getName());
        container.open();
    }

    public boolean openTrinkets(ServerPlayer viewer, ServerPlayer target, boolean canEdit, boolean offline) {
        if (!TrinketsIntegration.isAvailable()) {
            return false;
        }

        var slots = new ArrayList<Slot>();
        //? if >= 26.1
        //var trinkets = TrinketsApi.getAttachment(target);
        //? if < 26.1
        var trinkets = TrinketsApi.getTrinketComponent(target).orElse(null);
        for (var group : trinkets.getInventory().values()) {
            for (var inventory : group.values()) {
                for (var i = 0; i < inventory.getContainerSize(); i++) {
                    Slot slot;
                    if (canEdit) {
                        slot = new Slot(inventory, i, 0, 0);
                    } else {
                        slot = new ImmutableSlot(inventory, i, 0, 0);
                    }
                    slots.add(slot);
                }
            }
        }

        var size = slots.size();
        MenuType<ChestMenu> handlerType = null;
        for (var entry : INV_SIZES.entrySet()) {
            handlerType = entry.getValue();
            if (size <= entry.getKey()) {
                break;
            }
        }

        var container = new SimpleGui(handlerType, viewer, false) {
            @Override
            //? if >= 1.21.11
            //public void onPlayerClose(boolean wasManual) {
            //? if < 1.21.11
            public void onClose() {
                if (offline) {
                    PlayerUtils.saveOfflinePlayer(PlayerUtils.getLevel(viewer).getServer(), target);
                }
            }
        };

        for (var i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);
            //? if >= 26.1
            //container.setSlot(i, slot);
            //? if < 26.1
            container.setSlotRedirect(i, slot);
        }

        var barrier = createBarrierItem();
        for (var i = size; i < container.getSize(); i++) {
            container.setSlot(i, barrier);
        }

        container.setTitle(target.getName());
        container.open();
        return true;
    }

    private static ItemStack createBarrierItem() {
        //? if >= 26.1
        //var barrier = new ItemStack(Items.STAINED_GLASS_PANE.black());
        //?  if < 26.1
        var barrier = new ItemStack(Items.BLACK_STAINED_GLASS_PANE);
        ItemUtils.setCustomName(barrier, Component.literal(""));
        return barrier;
    }
}
