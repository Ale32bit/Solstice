package me.alexdevs.solstice.modules.teleportHere;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.teleportHere.commands.TeleportHereCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;

import java.util.Collection;
import java.util.Set;

public class TeleportHereModule extends ModuleBase.Toggleable {
    

    public TeleportHereModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("teleporthere"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new TeleportHereCommand(this));
    }

    public void teleportHere(ServerPlayer source, Collection<? extends Entity> targets) {
        var world = PlayerUtils.getLevel(source);
        var position = source.position();
        var yaw = source.getYRot();
        var pitch = source.getXRot();

        for (var target : targets) {
            //? if >= 1.21.4 {
            /*target.teleportTo(world, position.x, position.y, position.z, Set.of(), yaw, pitch, false);
            *///? } else {
            target.teleportTo(world, position.x, position.y, position.z, Set.of(), yaw, pitch);
            //? }
            target.setDeltaMovement(target.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            target.setOnGround(true);

            if (target instanceof PathfinderMob pathAwareEntity) {
                pathAwareEntity.getNavigation().stop();
            }
        }
    }
}
