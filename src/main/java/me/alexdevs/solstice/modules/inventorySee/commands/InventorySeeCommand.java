package me.alexdevs.solstice.modules.inventorySee.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.emi.trinkets.api.TrinketsApi;
import eu.pb4.sgui.api.gui.SimpleGui;
import me.alexdevs.solstice.api.command.LocalGameProfile;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.api.utils.ItemUtils;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.integrations.TrinketsIntegration;
import me.alexdevs.solstice.modules.inventorySee.ImmutableSlot;
import me.alexdevs.solstice.modules.inventorySee.InventorySeeModule;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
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
import java.util.Map;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class InventorySeeCommand extends ModCommand<InventorySeeModule> {
    public InventorySeeCommand(InventorySeeModule module) {
        super(module);
    }

    @Override
    public List<String> getNames() {
        return List.of("invsee", "inventorysee");
    }

    private static final LinkedHashMap<Integer, MenuType<ChestMenu>> invSizes = new LinkedHashMap<>();

    static {
        invSizes.put(9, MenuType.GENERIC_9x1);
        invSizes.put(18, MenuType.GENERIC_9x2);
        invSizes.put(27, MenuType.GENERIC_9x3);
        invSizes.put(36, MenuType.GENERIC_9x4);
        invSizes.put(45, MenuType.GENERIC_9x5);
        invSizes.put(54, MenuType.GENERIC_9x6);
    }

    private static ItemStack createBarrierItem() {
        //? if >= 26.1
        //var barrier = new ItemStack(Items.STAINED_GLASS_PANE.black());
        //?  if < 26.1
        var barrier = new ItemStack(Items.BLACK_STAINED_GLASS_PANE);
        ItemUtils.setCustomName(barrier, Component.literal(""));
        return barrier;
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> command(String name) {
        return literal(name)
                .requires(require(2))
                .then(argument("player", StringArgumentType.word())
                        .suggests(LocalGameProfile::suggest)
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayerOrException();
                            var profile = LocalGameProfile.getProfile(context, "player");
                            var targetOnline = PlayerUtils.isOnline(PlayerUtils.getId(profile));

                            if (!targetOnline && !Permissions.check(player, getPermissionNode("offline"), 3)) {
                                source.sendSuccess(() -> module.locale().get("offlineNotAllowed"), false);
                                return 0;
                            }

                            ServerPlayer target;
                            if (targetOnline) {
                                target = context.getSource().getServer().getPlayerList().getPlayer(PlayerUtils.getId(profile));
                                if (Permissions.check(target, getPermissionNode("exempt"), 3)) {
                                    source.sendSuccess(() -> module.locale().get("exempt"), false);
                                    return 0;
                                }
                            } else {
                                target = PlayerUtils.loadOfflinePlayer(profile);
                                if (Permissions.check(profile, getPermissionNode("exempt"), 3, source.getServer()).getNow(false)) {
                                    source.sendSuccess(() -> module.locale().get("exempt"), false);
                                    return 0;
                                }
                            }

                            var canEdit = Permissions.check(player, getPermissionNode("edit"), 3);

                            var inventory = target.getInventory();

                            var container = new SimpleGui(MenuType.GENERIC_9x5, player, false) {
                                @Override
                                //? if >= 1.21.11
                                //public void onPlayerClose(boolean wasManual) {
                                //? if < 1.21.11
                                public void onClose() {
                                    if (!targetOnline) {
                                        PlayerUtils.saveOfflinePlayer(target);
                                    }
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

                            var barrier = createBarrierItem();
                            for (var i = inventory.getContainerSize(); i < container.getSize(); i++) {
                                container.setSlot(i, barrier);
                            }

                            container.setTitle(target.getName());

                            container.open();

                            var map = Map.of(
                                    "user", Component.nullToEmpty(PlayerUtils.getName(target.getGameProfile()))
                            );
                            source.sendSuccess(() -> module.locale().get("openedInventory", map), true);

                            return 1;
                        })
                        .then(literal("trinkets")
                                .executes(context -> {
                                    var source = context.getSource();
                                    var player = source.getPlayerOrException();
                                    var profile = LocalGameProfile.getProfile(context, "player");
                                    var targetOnline = PlayerUtils.isOnline(PlayerUtils.getId(profile));

                                    if (!targetOnline && !Permissions.check(player, getPermissionNode("offline"), 3)) {
                                        source.sendSuccess(() -> module.locale().get("offlineNotAllowed"), false);
                                        return 0;
                                    }

                                    ServerPlayer target;
                                    if (targetOnline) {
                                        target = context.getSource().getServer().getPlayerList().getPlayer(PlayerUtils.getId(profile));
                                        if (Permissions.check(target, getPermissionNode("exempt"), 3)) {
                                            source.sendSuccess(() -> module.locale().get("exempt"), false);
                                            return 0;
                                        }
                                    } else {
                                        target = PlayerUtils.loadOfflinePlayer(profile);
                                        if (Permissions.check(profile, getPermissionNode("exempt"), 3, source.getServer()).getNow(false)) {
                                            source.sendSuccess(() -> module.locale().get("exempt"), false);
                                            return 0;
                                        }
                                    }

                                    if (!TrinketsIntegration.isAvailable()) {
                                        source.sendSuccess(() -> module.locale().get("trinketsNotInstalled"), false);
                                        return 0;
                                    }

                                    var canEdit = Permissions.check(player, getPermissionNode("edit"), 3);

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
                                                    //? >= 26.4
                                                    //slot = new Slot(inventory, i, 0, 0, Slot.Section.CONTAINER);
                                                    //? < 26.4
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
                                    for (var entry : invSizes.entrySet()) {
                                        handlerType = entry.getValue();
                                        if (size <= entry.getKey()) {
                                            break;
                                        }
                                    }

                                    var container = new SimpleGui(handlerType, player, false) {
                                        @Override
                                        //? if >= 1.21.11
                                        //public void onPlayerClose(boolean wasManual) {
                                        //? if < 1.21.11
                                        public void onClose() {
                                            if (!targetOnline) {
                                                PlayerUtils.saveOfflinePlayer(target);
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

                                    var map = Map.of(
                                            "user", Component.nullToEmpty(PlayerUtils.getName(target.getGameProfile()))
                                    );
                                    source.sendSuccess(() -> module.locale().get("openedTrinkets", map), true);

                                    return 1;
                                }))
                );
    }
}
