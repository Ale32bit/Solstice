package me.alexdevs.solstice.modules.spawn;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.ServerLocation;
import me.alexdevs.solstice.api.events.SolsticeEvents;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.modules.spawn.commands.FirstSpawnCommand;
import me.alexdevs.solstice.modules.spawn.commands.SetFirstSpawnCommand;
import me.alexdevs.solstice.modules.spawn.commands.SetSpawnCommand;
import me.alexdevs.solstice.modules.spawn.commands.SpawnCommand;
import me.alexdevs.solstice.modules.spawn.data.SpawnConfig;
import me.alexdevs.solstice.modules.spawn.data.SpawnLocale;
import me.alexdevs.solstice.modules.spawn.data.SpawnServerData;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;

public class SpawnModule extends ModuleBase.Toggleable {

    private final AtomicReference<MinecraftServer> serverRef;

    public SpawnModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData, AtomicReference<MinecraftServer> serverRef) {
        super(Solstice.ID.withPath("spawn"), configManager, localeManager, serverData, playerData);
        this.serverRef = serverRef;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void init() {
        registerLocale(SpawnLocale.MODULE);
        registerServerData(SpawnServerData.class, SpawnServerData::new);
        registerConfig(SpawnConfig.class, SpawnConfig::new);

        commands.add(new SpawnCommand(this));
        commands.add(new SetSpawnCommand(this));
        commands.add(new FirstSpawnCommand(this));
        commands.add(new SetFirstSpawnCommand(this));

        SolsticeEvents.WELCOME.register((player, server) -> {
            var firstSpawn = getFirstSpawn();
            if (firstSpawn == null) {
                // New player spawn coords is too much of a hassle to mixin. At least the dimension is handled...
                firstSpawn = getGlobalSpawnPosition();
            }
            // java moment
            final var finalSpawn = firstSpawn;

            // Send the next tick, twice, so it does not conflict with the "on-login" spawn setting.
            Solstice.nextTick(() -> Solstice.nextTick(() -> finalSpawn.teleport(player)));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var config = getConfig();
            if (config.globalSpawn.onLogin) {
                Solstice.nextTick(() -> {
                    getGlobalSpawnPosition().teleport(handler.getPlayer(), false);
                });
            }
        });

        SolsticeEvents.READY.register((instance, server) -> {
            var spawnData = getServerData();
            if (spawnData.spawn != null) {
                var legacy = spawnData.spawn;
                var world = legacy.getWorld(server);
                //? >= 1.21.11
                //world.setRespawnData(new LevelData.RespawnData(new GlobalPos(world.dimension(),new BlockPos((int) legacy.getX(), (int) legacy.getY(), (int) legacy.getZ())), legacy.getYaw(), legacy.getPitch()));
                //? < 1.21.11
                world.setDefaultSpawnPos(new BlockPos((int) legacy.getX(), (int) legacy.getY(), (int) legacy.getZ()), legacy.getYaw());
                spawnData.spawn = null;
            }
        });
    }

    public ServerLevel getGlobalSpawnWorld() {
        var targetWorld = getConfig().globalSpawn.targetSpawnWorld;

        var key = ResourceKey.create(Registries.DIMENSION, SolsticeIdentifier.parse(targetWorld).get());
        return serverRef.get().getLevel(key);
    }

    public ServerLocation getGlobalSpawnPosition() {
        return getWorldSpawn(getGlobalSpawnWorld());
    }

    public ServerLocation getWorldSpawn(ServerLevel world) {

        //? if >= 26.1 {
        /*var worldSpawnPosition = net.minecraft.world.phys.Vec3.atCenterOf(world.getRespawnData().pos());
        var worldSpawnYaw = world.getRespawnData().yaw();
        *///? } elif >= 1.21.11 {
        /*var worldSpawnPosition = world.getRespawnData().pos().getCenter();
        var worldSpawnYaw = world.getRespawnData().yaw();
        *///? } else {
        var worldSpawnPosition = world.getSharedSpawnPos().getCenter();
        var worldSpawnYaw = world.getSharedSpawnAngle();
        //? }
        var worldName = world.dimension().location().toString();

        if (world.dimension() != Level.OVERWORLD) {
            var spawnPoints = getServerData().spawnPoints;
            if (spawnPoints.containsKey(worldName)) {
                return spawnPoints.get(worldName);
            }
        }

        return new ServerLocation(
                worldSpawnPosition.x(), worldSpawnPosition.y(), worldSpawnPosition.z(),
                worldSpawnYaw, 0, world
        );
    }

    public SpawnConfig getConfig() {
        return configManager().getData(SpawnConfig.class);
    }

    public SpawnServerData getServerData() {
        return serverData().getData(SpawnServerData.class);
    }

    public void sendToSpawn(ServerPlayer player, ServerLevel world) {
        var pos = getWorldSpawn(world);
        pos.teleport(player);
    }

    public @Nullable ServerLocation getFirstSpawn() {
        return serverData().getData(SpawnServerData.class).firstSpawn;
    }

    public void setFirstSpawn(ServerLocation location) {
        getServerData().firstSpawn = location;
    }

    public void clearFirstSpawn() {
        getServerData().firstSpawn = null;
    }

    public boolean teleportFirstSpawn(ServerPlayer player) {
        var firstSpawn = getFirstSpawn();
        if (firstSpawn == null) {
            return false;
        }

        firstSpawn.teleport(player);
        return true;
    }

    public void setWorldSpawn(ServerLevel world, ServerLocation location) {
        // world spawn point is ignored on non-overworld levels
        if (world.dimension() == Level.OVERWORLD) {
            //? >= 1.21.11
            //world.setRespawnData(new LevelData.RespawnData(new GlobalPos(location.getWorldKey(), new BlockPos(location.getBlockPos().getX(), location.getBlockPos().getY(), location.getBlockPos().getZ())), location.getYaw(), location.getPitch()));
            //? < 1.21.11
            world.setDefaultSpawnPos(location.getBlockPos(), location.getYaw());
        } else {
            getServerData().spawnPoints.put(location.getWorld(), location);
        }
    }
}
