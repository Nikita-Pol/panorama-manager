package net.nikibropol.panoramamanager.client;

import net.minecraft.network.chat.Component;

public enum PanoramaCategory {
    ALL,
    VANILLA,
    BUILTIN,
    MINE,
    RESOURCE_PACK,
    MOD;

    public Component displayName() {
        return Component.translatable("panorama-manager.category." + name().toLowerCase());
    }
}
