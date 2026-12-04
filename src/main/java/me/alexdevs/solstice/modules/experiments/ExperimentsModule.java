package me.alexdevs.solstice.modules.experiments;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.module.ModCommand;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.api.utils.EntityUtils;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.core.Scheduler;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.modules.experiments.commands.*;
import me.alexdevs.solstice.modules.experiments.data.ExperimentsConfig;
import me.alexdevs.solstice.modules.miscellaneous.DummyExplosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ExperimentsModule extends ModuleBase {
    //? if >= 26.1
    //public static final EntityType<?> CAT = net.minecraft.world.entity.EntityTypes.CAT;
    //? if < 26.1
    public static final EntityType<?> CAT = EntityType.CAT;

    private final Scheduler scheduler;

    public ExperimentsModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, Scheduler scheduler) {
        super(Solstice.ID.withPath("experiments"), configManager, localeManager, serverData, playerData);
        this.scheduler = scheduler;
    }

    @Override
    public void init() {
        registerConfig(ExperimentsConfig.class, ExperimentsConfig::new);

        commands.add(new TimeSpanCommand(this));
        commands.add(new FlagsCommand(this));
        commands.add(new SafeTeleportCommand(this));
        commands.add(new ButtonCommand(this));
        commands.add(new KittyCannonCommand(this));
        commands.add(new RocketCommand(this));
        commands.add(new LengthCommand(this));
    }

    public ExperimentsConfig getConfig() {
        return configManager().getData(ExperimentsConfig.class);
    }

    @Override
    public Collection<? extends ModCommand<?>> getCommands() {
        if (getConfig().enabled) {
            return commands;
        } else {
            return List.of();
        }
    }

    public boolean safeTeleport(ServerPlayer player, ServerLocation location) {
        return location.safeTeleport(player);
    }

    public void kittyCannon(ServerPlayer player) {
        var world = PlayerUtils.getLevel(player);

        EntityUtils.createWithCommand(CAT, world, entity -> {
            entity.setDeltaMovement(player.getLookAngle().scale(3.5));
            entity.setPos(player.getEyePosition().add(player.getLookAngle()));
            world.addFreshEntity(entity);

            scheduler.scheduleSync(() -> {
                var pos = entity.position();
                DummyExplosion.spawn(world, pos, 0);
                entity.remove(Entity.RemovalReason.DISCARDED);
            }, 1, TimeUnit.SECONDS);
        }, player.blockPosition().above(), true, false);
    }

    public void rocket(Collection<? extends Entity> targets, boolean explode, float power) {
        for (var entity : targets) {
            if (explode) {
                var world = (ServerLevel) entity.level();
                var pos = entity.position();
                DummyExplosion.spawn(world, pos, power * 2);
                world.playSound(null,
                        pos.x, pos.y, pos.z,
                        SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.MASTER,
                        2, 1);
            }

            entity.push(0, power, 0);
            //? >= 26.3
            //entity.syncVelocity = true;
            //? < 26.3
            entity.hurtMarked = true;
        }
    }
}
