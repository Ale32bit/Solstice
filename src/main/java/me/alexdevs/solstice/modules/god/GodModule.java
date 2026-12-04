package me.alexdevs.solstice.modules.god;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.god.commands.GodCommand;
import me.alexdevs.solstice.modules.god.data.GodLocale;
import me.alexdevs.solstice.modules.god.data.GodPlayerData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
public class GodModule extends ModuleBase.Toggleable {
    

    public GodModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("god"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(GodLocale.MODULE);
        registerPlayerData(GodPlayerData.class, GodPlayerData::new);

        commands.add(new GodCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();

            var data = playerData().get(player).getData(GodPlayerData.class);
            if(data.invulnerabilityEnabled) {
                var abilities = player.getAbilities();
                abilities.invulnerable = true;
                player.onUpdateAbilities();
            }
        });
    }

    public boolean toggleGod(ServerPlayer player) {
        var abilities = player.getAbilities();
        abilities.invulnerable = !abilities.invulnerable;
        player.onUpdateAbilities();

        var data = playerData().get(player).getData(GodPlayerData.class);
        data.invulnerabilityEnabled = abilities.invulnerable;

        return abilities.invulnerable;
    }
}
