package me.alexdevs.solstice.modules.fly;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.fly.commands.FlyCommand;
import me.alexdevs.solstice.modules.fly.data.FlyLocale;
import me.alexdevs.solstice.modules.fly.data.FlyPlayerData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
public class FlyModule extends ModuleBase.Toggleable {
    

    public FlyModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("fly"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(FlyLocale.MODULE);
        registerPlayerData(FlyPlayerData.class, FlyPlayerData::new);

        commands.add(new FlyCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();

            var data = playerData().get(player).getData(FlyPlayerData.class);
            if(data.flightEnabled) {
                var abilities = player.getAbilities();
                abilities.mayfly = true;
                player.onUpdateAbilities();
            }
        });
    }

    public boolean toggleFly(ServerPlayer player) {
        var abilities = player.getAbilities();
        abilities.mayfly = !abilities.mayfly;

        var data = playerData().get(player).getData(FlyPlayerData.class);
        data.flightEnabled = abilities.mayfly;

        if (!abilities.mayfly) {
            abilities.flying = false;
        }

        player.onUpdateAbilities();
        return abilities.mayfly;
    }
}
