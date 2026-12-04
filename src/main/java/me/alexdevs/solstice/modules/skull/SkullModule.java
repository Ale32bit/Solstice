package me.alexdevs.solstice.modules.skull;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.ItemUtils;
import me.alexdevs.solstice.modules.skull.commands.SkullCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SkullModule extends ModuleBase.Toggleable {


    public SkullModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("skull"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new SkullCommand(this));
    }

    public ItemStack createSkull(String name) {
        var skull = Items.PLAYER_HEAD.getDefaultInstance();
        name = name.substring(0, Math.min(name.length(), 16));
        ItemUtils.setProfileByName(skull, name);
        return skull;
    }

    public void giveSkull(ServerPlayer player, String name) {
        player.getInventory().add(createSkull(name));
    }
}
