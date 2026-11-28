package dev.kurai.uhc.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Registry;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.AsyncStructureSpawnEvent;
import org.bukkit.generator.structure.Structure;

import java.util.Set;

public final class UltraHardcoreStructureListener implements Listener {

    private static final Registry<Structure> STRUCTURES =
            RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE);

    private final String worldName;
    private final Set<String> allowedStructures;

    public UltraHardcoreStructureListener(final String worldName, final Set<String> allowedStructures) {
        this.worldName = worldName;
        this.allowedStructures = allowedStructures;
    }

    @EventHandler
    public void onStructureSpawn(final AsyncStructureSpawnEvent event) {
        if (event.getWorld().getName().equals(this.worldName)
                && !this.allowedStructures.contains(STRUCTURES.getKeyOrThrow(event.getStructure()).asString())) {
            event.setCancelled(true);
        }
    }
}
