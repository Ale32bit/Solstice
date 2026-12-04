package me.alexdevs.solstice.modules.smite;

import me.alexdevs.solstice.Solstice;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.smite.commands.SmiteCommand;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.api.Raycast;
import me.alexdevs.solstice.api.utils.EntityUtils;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.HitResult;

import java.util.Collection;

public class SmiteModule extends ModuleBase.Toggleable {
    //? if >= 26.1
    //public static final EntityType<?> ENTITY_TYPE = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT;
    //? if < 26.1
    public static final EntityType<?> ENTITY_TYPE = EntityType.LIGHTNING_BOLT;
    public static final int MAX_TIMES = 1024;
    public static final int MAX_DISTANCE = 512;

    public SmiteModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("smite"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        commands.add(new SmiteCommand(this));
    }

    public boolean smiteLookedAt(ServerPlayer player) {
        var result = Raycast.cast(player, MAX_DISTANCE);
        if (result.getType() == HitResult.Type.MISS) {
            return false;
        }

        summon(PlayerUtils.getLevel(player), result.getBlockPos().above());
        return true;
    }

    public int smite(ServerPlayer player, Collection<? extends Entity> targets, int times) {
        if (targets.isEmpty()) {
            return 0;
        }

        if (targets.size() * times > MAX_TIMES) {
            times = MAX_TIMES / targets.size();
            if (times == 0) {
                times = 1;
            }
        }

        for (var i = 0; i < times; i++) {
            for (var target : targets) {
                summon(PlayerUtils.getLevel(player), target.blockPosition());
            }
        }

        return targets.size();
    }

    private void summon(ServerLevel world, BlockPos pos) {
        EntityUtils.createWithCommand(ENTITY_TYPE, world, world::addFreshEntity, pos, false, false);
    }
}
