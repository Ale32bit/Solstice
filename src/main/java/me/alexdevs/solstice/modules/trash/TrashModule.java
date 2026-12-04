package me.alexdevs.solstice.modules.trash;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.trash.commands.TrashCommand;
import me.alexdevs.solstice.modules.trash.data.TrashLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;

public class TrashModule extends ModuleBase.Toggleable {
    

    public TrashModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("trash"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(TrashLocale.MODULE);

        commands.add(new TrashCommand(this));
    }

    public void open(ServerPlayer player) {
        player.openMenu(
                new SimpleMenuProvider((syncId, inventory, playerx) ->
                        ChestMenu.threeRows(syncId, inventory),
                        locale().get("trash")));
    }
}
