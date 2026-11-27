package dev.kurai.uhc.module.component;

import dev.kurai.uhc.ecs.component.Component;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.UUID;

public record ModuleResourcePackComponent(Collection<ResourcePack> packs) implements Component {

    public ResourcePackRequest request() {
        return ResourcePackRequest.resourcePackRequest()
                .packs(this.packs.stream().map(ResourcePack::info).toList())
                .build();
    }

    public record ResourcePack(String url, String hash) {

        public ResourcePackInfo info() {
            return ResourcePackInfo.resourcePackInfo(
                    UUID.nameUUIDFromBytes(this.url.getBytes(StandardCharsets.UTF_8)), URI.create(this.url), this.hash);
        }
    }
}
