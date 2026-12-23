package net.nikibropol.panoramamanager.client;

import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public record ModSource(ModMetadata mod, Path folder, String location) implements PanoramaSource {
    public static ModSource load(ModMetadata mod, Path root, Path folder) {
        String location = root.relativize(folder).toString().replace('\\', '/');
        if (location.endsWith("/")) {
            location = location.substring(0, location.length() - 1);
        }
        return new ModSource(mod, folder, location);
    }

    @Override
    public Component name() {
        return Component.literal(location.substring(location.lastIndexOf('/') + 1));
    }

    @Override
    public PanoramaCategory category() {
        return PanoramaCategory.MOD;
    }

    @Override
    public String id() {
        return "mod:" + mod.getId() + "/" + location;
    }

    @Override
    public InputStream openSide(int side) throws IOException {
        return Files.newInputStream(folder.resolve("panorama_" + side + ".png"));
    }

    @Override
    public Component info() {
        return Component.literal(mod.getName());
    }
}
