package dev.kurai.uhc.listener.game;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientResourcePackStatus;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientResourcePackStatus.Result;
import dev.kurai.uhc.module.component.ModuleResourcePackComponent;
import dev.kurai.uhc.module.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

import static dev.kurai.uhc.util.CC.prefix;
import static net.kyori.adventure.text.Component.text;

@RequiredArgsConstructor
public final class ResourcePackListener extends PacketListenerAbstract implements Listener {

    private final Plugin plugin;
    private final ModuleService moduleService;

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        Bukkit.getScheduler()
                .runTaskLater(
                        this.plugin,
                        () -> {
                            final ModuleResourcePackComponent component = this.moduleService
                                    .getCurrentModule()
                                    .getComponent(ModuleResourcePackComponent.class);
                            if (component != null) {
                                event.getPlayer().sendResourcePacks(component.request());
                            }
                        },
                        20L);
    }

    @Override
    public void onPacketReceive(final PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.RESOURCE_PACK_STATUS) {
            final WrapperPlayClientResourcePackStatus packet = new WrapperPlayClientResourcePackStatus(event);
            final Player player = event.getPlayer();
            final Result result = packet.getResult();
            if (result == Result.DOWNLOADED) {
                player.sendMessage(prefix("Vous avez téléchargé les&d packs de ressource&r avec&a succès&r."));
                return;
            }

            if (result == Result.DECLINED
                    || result == Result.DISCARDED
                    || result == Result.FAILED_DOWNLOAD
                    || result == Result.FAILED_RELOAD
                    || result == Result.INVALID_URL) {
                Bukkit.getScheduler()
                        .runTask(
                                this.plugin,
                                () -> player.kick(text(
                                        "Le pack étant obligatoire, vous avez été expulsé de la partie pour l'avoir refusé.")));
            }
        }
    }
}
