package dev.kurai.uhc.util;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.google.common.collect.Lists;
import dev.kurai.uhc.event.defaults.sit.PlayerSitEvent;
import dev.kurai.uhc.event.defaults.sit.PlayerUnsitEvent;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SitUtil {

    private static final PlayerManager PLAYER_MANAGER = PacketEvents.getAPI().getPlayerManager();
    private static final Map<UUID, Integer> SEATS = new ConcurrentHashMap<>();

    public static void sit(final Player player, final Plugin plugin) {
        sit(player, -1L, plugin);
    }

    public static void sit(final Player player, final long ticks, final Plugin plugin) {
        if (isSit(player)) {
            removeFromSit(player);
        }

        final PlayerSitEvent event = new PlayerSitEvent(player, ticks);
        if (event.callEvent()) {
            final int fakeEntity = SpigotReflectionUtil.generateEntityId();
            final WrapperPlayServerSpawnEntity spawnPacket = new WrapperPlayServerSpawnEntity(
                    fakeEntity,
                    UUID.randomUUID(),
                    EntityTypes.ARMOR_STAND,
                    SpigotConversionUtil.fromBukkitLocation(
                            player.getLocation().clone().add(0, -player.getEyeHeight(), 0)),
                    0F,
                    0,
                    new Vector3d(0, 0, 0));

            final WrapperPlayServerSetPassengers passengersPacket =
                    new WrapperPlayServerSetPassengers(fakeEntity, new int[] {player.getEntityId()});

            final var metadata = Lists.<EntityData<?>>newArrayList();
            metadata.add(new EntityData<>(0, EntityDataTypes.BYTE, (byte) 0x20));

            final WrapperPlayServerEntityMetadata metadataPacket = new WrapperPlayServerEntityMetadata(fakeEntity, metadata);
            final User user = PLAYER_MANAGER.getUser(player);
            user.sendPacket(spawnPacket);
            user.sendPacket(metadataPacket);
            user.sendPacket(passengersPacket);

            SEATS.put(player.getUniqueId(), fakeEntity);

            if (event.getDurationInTicks() != -1) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> removeFromSit(player), event.getDurationInTicks());
            }
        }
    }

    public static void removeFromSit(final Player player) {
        if (isSit(player)) {
            if (new PlayerUnsitEvent(player).callEvent()) {
                final User user = PLAYER_MANAGER.getUser(player);
                final Integer seat = SEATS.remove(player.getUniqueId());
                if (seat != null) {
                    user.sendPacket(new WrapperPlayServerSetPassengers(seat, new int[0]));
                    user.sendPacket(new WrapperPlayServerDestroyEntities(seat));
                }
            }
        }
    }

    public static boolean isSit(final Player player) {
        return isSit(player.getUniqueId());
    }

    public static boolean isSit(final UUID uniqueId) {
        return SEATS.containsKey(uniqueId);
    }
}
