package dev.kurai.uhc.util.packet;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

public sealed interface PacketWrapper permits PacketEventsWrapper {

    static PacketWrapper createPacketWrapper(final com.github.retrooper.packetevents.wrapper.PacketWrapper<?> packet) {
        return new PacketEventsWrapper(packet);
    }

    void send(final Player player);

    default void send() {
        for (final var player : Bukkit.getOnlinePlayers()) {
            this.send(player);
        }
    }

    default void send(final Predicate<Player> filter) {
        this.send(Bukkit.getOnlinePlayers().stream().filter(filter).toList());
    }

    default void send(final Iterable<? extends Player> players) {
        for (final var player : players) {
            this.send(player);
        }
    }
}
