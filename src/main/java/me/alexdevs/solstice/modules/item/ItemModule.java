package me.alexdevs.solstice.modules.item;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.item.commands.ItemLoreCommand;
import me.alexdevs.solstice.modules.item.commands.ItemNameCommand;
import me.alexdevs.solstice.modules.item.commands.MoreCommand;
import me.alexdevs.solstice.modules.item.commands.RepairCommand;
import me.alexdevs.solstice.modules.item.data.ItemLocale;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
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
}
