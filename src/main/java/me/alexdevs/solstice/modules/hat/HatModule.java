package me.alexdevs.solstice.modules.hat;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.hat.commands.HatCommand;
import me.alexdevs.solstice.modules.hat.data.HatConfig;
import me.alexdevs.solstice.modules.hat.data.HatLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.utils.ResourceUtils;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.Stream;
public class HatModule extends ModuleBase.Toggleable {
    

    public HatModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("hat"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerConfig(HatConfig.class, HatConfig::new);
        registerLocale(HatLocale.MODULE);

        commands.add(new HatCommand(this));
    }

    public HatConfig getConfig() {
        return configManager().getData(HatConfig.class);
    }

    public List<String> getConfigTags() {
        return getConfig().filter.stream().filter(s -> s.startsWith("#")).toList();
    }

    public List<String> getConfigItems() {
        return getConfig().filter.stream().filter(s -> !s.startsWith("#")).toList();
    }

    public boolean isInFilter(String key) {
        if (key.startsWith("#")) {
            return getConfigTags().contains(key);
        } else {
            return getConfigItems().contains(key);
        }
    }

    public boolean isInFilter(Stream<TagKey<Item>> stream) {
        var tags = getConfigTags().stream().map(t -> t.substring(1)).toList();
        var iter = stream.iterator();
        while (iter.hasNext()) {
            var tag = iter.next();
            if(tags.contains(tag.location().toString()))
                return true;
        }
        return false;
    }

    public HatResult swapHat(ServerPlayer player) {
        var handStack = player.getMainHandItem();
        if (handStack.isEmpty()) {
            return HatResult.NO_ITEM;
        }

        var config = getConfig();

        //? if >= 26.1 {
        /*var itemId = ResourceUtils.identifier(handStack.typeHolder().unwrapKey().get()).toString();
        var tags = handStack.typeHolder().tags();
        *///? } else {
        var itemId = ResourceUtils.identifier(handStack.getItemHolder().unwrapKey().get()).toString();
        var tags = handStack.getTags();
        //? }

        if (config.whitelistFilter) {
            if (!isInFilter(itemId) && !isInFilter(tags)) {
                return HatResult.NOT_ALLOWED;
            }
        } else {
            if (isInFilter(itemId) || isInFilter(tags)) {
                return HatResult.NOT_ALLOWED;
            }
        }

        var inventory = player.getInventory();

        //? if < 1.21.11 {
        var oldHeadStack = inventory.armor.get(3).copyAndClear(); // head slot
        var newHeadStack = handStack.copyAndClear();
        inventory.setItem(inventory.selected, oldHeadStack);
        inventory.armor.set(3, newHeadStack);
        //? } else {
        /*var oldHeadStack = player.getItemBySlot(EquipmentSlot.HEAD);
        var newHeadStack = handStack.copyAndClear();
        inventory.setItem(inventory.getSelectedSlot(), oldHeadStack.copyAndClear());
        player.setItemSlot(EquipmentSlot.HEAD, newHeadStack);
        *///? }

        return HatResult.SWAPPED;
    }

    public enum HatResult {
        SWAPPED,
        NO_ITEM,
        NOT_ALLOWED
    }
}
