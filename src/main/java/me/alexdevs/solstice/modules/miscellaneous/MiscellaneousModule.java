package me.alexdevs.solstice.modules.miscellaneous;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.modules.miscellaneous.commands.*;
import me.alexdevs.solstice.modules.miscellaneous.data.MiscellaneousLocale;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MiscellaneousModule extends ModuleBase.Toggleable {
    public static final float DEFAULT_FLY_SPEED = 0.05F;

    private final Map<UUID, Boolean> commandSleeping = new ConcurrentHashMap<>();

    public MiscellaneousModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("miscellaneous"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        registerLocale(MiscellaneousLocale.MODULE);

        commands.add(new EffectsCommand(this));
        commands.add(new SleepCommand(this));
        commands.add(new NudgeCommand(this));
        commands.add(new TopCommand(this));
        commands.add(new SpeedCommand(this));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> commandSleeping.remove(handler.getPlayer().getUUID()));
        EntitySleepEvents.STOP_SLEEPING.register((entity, pos) -> commandSleeping.remove(entity.getUUID()));

        EntitySleepEvents.ALLOW_RESETTING_TIME.register(player -> {
            if (commandSleeping.getOrDefault(player.getUUID(), false)) {
                //? >= 1.21.11
                //return !(!player.level().dimensionType().hasFixedTime() && player.level().getSkyDarken() < 4);
                //? < 1.21.11
                return !player.level().isDay();
            }

            return true;
        });
    }

    public boolean isCommandSleep(LivingEntity entity) {
        return commandSleeping.getOrDefault(entity.getUUID(), false);
    }

    /**
     * Make the entity sleep regardless of the bed check.
     * <p>
     * No, this does not euthanize the entity.
     *
     * @param entity The entity to make sleep
     */
    public void putToSleep(LivingEntity entity) {
        commandSleeping.put(entity.getUUID(), true);
        entity.startSleeping(entity.blockPosition());
        if (entity instanceof ServerPlayer player) {
            PlayerUtils.getLevel(player).updateSleepingPlayerList();
        }
    }

    public void setWalkingSpeed(ServerPlayer player, float speedMultiplier) {
        var attributes = player.getAttributes();
        var instance = attributes.getInstance(Attributes.MOVEMENT_SPEED);
        var id = Solstice.ID.withPath("walking_speed_multiplier");

        if (speedMultiplier == 1) {
            instance.removeModifier(id.get());
        } else {
            var modifier = new AttributeModifier(id.get(), speedMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            instance.addOrUpdateTransientModifier(modifier);
        }
    }

    public void setFlyingSpeed(ServerPlayer player, float speedMultiplier) {
        var abilities = player.getAbilities();
        abilities.setFlyingSpeed(DEFAULT_FLY_SPEED * speedMultiplier);
        player.onUpdateAbilities();
    }

    public void nudge(MinecraftServer server, Collection<? extends Entity> entities, float power, boolean quiet) {
        var random = server.overworld().getRandom();

        for (var entity : entities) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }

            var angle = random.nextDouble() * Math.PI * 2;
            var vec = new Vec3(Math.sin(angle), 0, Math.cos(angle)).normalize().scale(power);

            living.setDeltaMovement(vec);
            //? >= 26.3
            //living.syncVelocity = true;
            //? < 26.3
            living.hurtMarked = true;

            if (!quiet && entity instanceof ServerPlayer player) {
                var pitch = (float) (Math.sin(random.nextDouble() * Math.PI * 2) / 10 + 1);
                PlayerUtils.playSound(player, SoundEvents.PLAYER_ATTACK_NODAMAGE, 1f, pitch);
            }
        }
    }

    public void teleportTop(ServerPlayer player) {
        var world = player.level();
        var top = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, player.blockPosition());
        //? if >= 26.1
        //var pos = net.minecraft.world.phys.Vec3.atCenterOf(top);
        //? if < 26.1
        var pos = top.getCenter();

        player.teleportTo(pos.x(), pos.y(), pos.z());
        player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, 0.0, 1.0));
        player.setOnGround(true);
    }
}
