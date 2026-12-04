package me.alexdevs.solstice.modules.kit;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.events.SolsticeEvents;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.gui.SimpleGui;
import me.alexdevs.solstice.api.utils.ItemUtils;
import me.alexdevs.solstice.modules.kit.commands.KitCommand;
import me.alexdevs.solstice.modules.kit.commands.KitsCommand;
import me.alexdevs.solstice.modules.kit.data.*;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
public class KitModule extends ModuleBase.Toggleable {
    private static final LinkedHashMap<Integer, MenuType<ChestMenu>> INV_SIZES = new LinkedHashMap<>();

    static {
        INV_SIZES.put(9, MenuType.GENERIC_9x1);
        INV_SIZES.put(18, MenuType.GENERIC_9x2);
        INV_SIZES.put(27, MenuType.GENERIC_9x3);
        INV_SIZES.put(36, MenuType.GENERIC_9x4);
        INV_SIZES.put(45, MenuType.GENERIC_9x5);
        INV_SIZES.put(54, MenuType.GENERIC_9x6);
    }

    public KitModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("kit"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(KitConfig.class, KitConfig::new);
        registerLocale(KitLocale.MODULE);
        registerPlayerData(KitPlayerData.class, KitPlayerData::new);
        registerServerData(KitServerData.class, KitServerData::new);

        commands.add(new KitCommand(this));
        commands.add(new KitsCommand(this));

        SolsticeEvents.WELCOME.register((player, server) -> {
            for (var kit : getKits().entrySet()) {
                if (kit.getValue().firstJoin) {
                    claimKit(player, kit.getKey());
                }
            }
        });
    }

    public Map<String, Kit> getKits() {
        return serverData().getData(KitServerData.class).kits;
    }

    public List<String> getKitNames() {
        return List.copyOf(getKits().keySet());
    }

    public Optional<Kit> getKit(String name) {
        return Optional.ofNullable(getKits().get(name));
    }

    public boolean createKit(MinecraftServer server, String name, List<ItemStack> items) {
        var kits = getKits();
        if (kits.containsKey(name)) {
            return false;
        }
        var kit = new Kit();
        kit.itemStacks = items.stream().map(item -> Utils.serializeItemStack(server, item)).toList();
        kits.put(name, kit);
        return true;
    }

    /**
     * Claim a kit regardless if the player could claim it.
     * Also flag the player as having it claimed.
     *
     * @param player Player
     * @param name   Kit name
     */
    public void claimKit(ServerPlayer player, String name) {
        var playerData = playerData().get(player).getData(KitPlayerData.class);
        var kit = getKits().get(name);
        var items = kit.getItemStacks(player.getServer());
        var inventory = player.getInventory();
        for (var stack : items) {
            inventory.add(stack);
        }
        playerData.claimedKits.put(name, new Date());
    }

    /**
     * Check if a player has permission to claim a kit.
     *
     * @param player Player
     * @param name   Kit name
     * @return Whether the player has permission to claim the kit.
     */
    public boolean hasKitPermission(ServerPlayer player, String name) {
        var config = configManager().getData(KitConfig.class);
        if (config.requirePermission) {
            return Permissions.check(player, getPermissionNode("kits." + name), 2);
        } else {
            return Permissions.check(player, getPermissionNode("kits." + name), true);
        }
    }

    /**
     * Check if a player could technically claim the kit regardless of permission.
     * This method checks the oneTime flag and cooldown.
     *
     * @param player Player
     * @param name   Kit name
     * @return Whether the player could claim the kit.
     */
    public boolean couldClaimKit(ServerPlayer player, String name) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }

        var playerData = playerData().get(player).getData(KitPlayerData.class);
        return canClaim(kit, playerData, name, new Date());
    }

    public static boolean canClaim(Kit kit, KitPlayerData playerData, String name, Date now) {
        if (kit.oneTime && playerData.claimedKits.containsKey(name)) {
            return false;
        }

        return cooldownRemainingSeconds(kit, playerData, name, now) <= 0;
    }

    public static int cooldownRemainingSeconds(Kit kit, KitPlayerData playerData, String name, Date now) {
        if (kit.cooldownSeconds <= 0 || !playerData.claimedKits.containsKey(name)) {
            return 0;
        }

        var elapsed = (now.getTime() - playerData.claimedKits.get(name).getTime()) / 1000L;
        var remaining = kit.cooldownSeconds - elapsed;
        if (remaining <= 0) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, remaining);
    }

    public ClaimResult tryClaimKit(ServerPlayer player, String name) {
        if (!hasKitPermission(player, name)) {
            return ClaimResult.noPermission();
        }

        var kit = getKits().get(name);
        if (kit == null) {
            return ClaimResult.notFound();
        }

        var playerData = playerData().get(player).getData(KitPlayerData.class);
        if (kit.oneTime && playerData.claimedKits.containsKey(name)) {
            return ClaimResult.alreadyClaimed();
        }

        var remaining = cooldownRemainingSeconds(kit, playerData, name, new Date());
        if (remaining > 0) {
            return ClaimResult.onCooldown(remaining);
        }

        claimKit(player, name);
        return ClaimResult.claimed();
    }

    public boolean deleteKit(String name) {
        return getKits().remove(name) != null;
    }

    public boolean setFirstJoin(String name, boolean value) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }
        kit.firstJoin = value;
        return true;
    }

    public boolean setCooldown(String name, int seconds) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }
        kit.cooldownSeconds = seconds;
        return true;
    }

    public boolean setOneTime(String name, boolean value) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }
        kit.oneTime = value;
        return true;
    }

    public boolean setIcon(String name, String icon) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }
        kit.icon = icon;
        return true;
    }

    public boolean openCreateGui(ServerPlayer player, String name, Consumer<Boolean> onClose) {
        if (getKits().containsKey(name)) {
            return false;
        }

        var kitInventory = new KitInventory();
        var container = new SimpleGui(MenuType.GENERIC_9x3, player, false) {
            @Override
            //? if >= 1.21.11
            //public void onPlayerClose(boolean wasManual) {
            //? if < 1.21.11
            public void onClose() {
                onClose.accept(createKit(player.getServer(), name, Utils.getItemStacks(kitInventory)));
            }
        };

        Utils.redirect(container, kitInventory);
        container.setTitle(locale().get("newKitTitle", Map.of("kit", Component.nullToEmpty(name))));
        container.open();
        return true;
    }

    public boolean openEditGui(ServerPlayer player, String name, Consumer<Boolean> onClose) {
        var kit = getKits().get(name);
        if (kit == null) {
            return false;
        }

        var kitInventory = Utils.createInventory(kit.getItemStacks(player.getServer()));
        var container = new SimpleGui(MenuType.GENERIC_9x3, player, false) {
            @Override
            //? if >= 1.21.11
            //public void onPlayerClose(boolean wasManual) {
            //? if < 1.21.11
            public void onClose() {
                kit.itemStacks = Utils.getItemStacks(kitInventory).stream()
                        .map(item -> Utils.serializeItemStack(player.getServer(), item))
                        .toList();
                onClose.accept(true);
            }
        };

        Utils.redirect(container, kitInventory);
        container.setTitle(locale().get("editKitTitle", Map.of("kit", Component.nullToEmpty(name))));
        container.open();
        return true;
    }

    public void openKitsGui(ServerPlayer player, Consumer<String> claimAction) {
        var playerAvailableKits = getPlayerKitNames(player);
        var size = playerAvailableKits.size();

        MenuType<ChestMenu> handlerType = null;
        for (var entry : INV_SIZES.entrySet()) {
            handlerType = entry.getValue();
            if (size <= entry.getKey()) {
                break;
            }
        }

        var gui = new SimpleGui(handlerType, player, false);
        refreshKitsGui(player, gui, claimAction);
        gui.setTitle(locale().get("kits"));
        gui.open();
    }

    private void refreshKitsGui(ServerPlayer player, SimpleGui gui, Consumer<String> claimAction) {
        var playerAvailableKits = getPlayerKitNames(player);
        var kits = getKits();
        var size = playerAvailableKits.size();

        for (var i = 0; i < Math.min(size, 54); i++) {
            var kitName = playerAvailableKits.get(i);
            var kit = kits.get(kitName);
            var canClaim = couldClaimKit(player, kitName);
            var icon = kit.getIcon(player.getServer());

            var placeholders = Map.of(
                    "kit", Component.nullToEmpty(kitName)
            );
            Component kitNameComponent;
            Component kitLoreComponent;
            if (canClaim) {
                kitNameComponent = Component.nullToEmpty(kitName);
                kitLoreComponent = locale().get("claimKit", placeholders);
                ItemUtils.setGlint(icon, true);
            } else {
                kitNameComponent = locale().get("kitsUnavailableName", placeholders);
                kitLoreComponent = locale().get("kitsUnavailableLore", placeholders);
            }
            ItemUtils.setCustomName(icon, kitNameComponent);
            ItemUtils.setLore(icon, List.of(kitLoreComponent));

            //? if >= 26.1
            //gui.setSlot(i, new eu.pb4.sgui.api.elements.GuiElementBuilder(icon).setCallback((syncId, clickType, input, slotGui) -> {
            //? if < 26.1
            gui.setSlot(i, new GuiElement(icon, (syncId, clickType, slotActionType) -> {
                claimAction.accept(kitName);
                refreshKitsGui(player, gui, claimAction);
            })
            //? if >= 26.1
            //.build()
            );
        }
    }

    public List<String> getPlayerKitNames(ServerPlayer player) {
        return getKits().keySet().stream().filter(kit -> hasKitPermission(player, kit)).toList();
    }

    public record ClaimResult(Status status, int remainingSeconds) {
        public enum Status {
            CLAIMED,
            NO_PERMISSION,
            NOT_FOUND,
            ALREADY_CLAIMED,
            ON_COOLDOWN
        }

        public static ClaimResult claimed() {
            return new ClaimResult(Status.CLAIMED, 0);
        }

        public static ClaimResult noPermission() {
            return new ClaimResult(Status.NO_PERMISSION, 0);
        }

        public static ClaimResult notFound() {
            return new ClaimResult(Status.NOT_FOUND, 0);
        }

        public static ClaimResult alreadyClaimed() {
            return new ClaimResult(Status.ALREADY_CLAIMED, 0);
        }

        public static ClaimResult onCooldown(int remainingSeconds) {
            return new ClaimResult(Status.ON_COOLDOWN, remainingSeconds);
        }
    }
}
