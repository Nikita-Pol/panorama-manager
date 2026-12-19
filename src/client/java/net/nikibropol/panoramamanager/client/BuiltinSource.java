package net.nikibropol.panoramamanager.client;

import net.minecraft.network.chat.Component;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public record BuiltinSource(Path folder, String customName) implements PanoramaSource {
    public static BuiltinSource load(Path folder) {
        String customName = null;
        Path nameFile = folder.resolve(FolderSource.NAME_FILE);
        if (Files.exists(nameFile)) {
            try {
                String text = Files.readString(nameFile).trim();
                if (!text.isEmpty()) {
                    customName = text;
                }
            } catch (IOException e) {
                PanoramaManager.LOGGER.warn("Couldn't read panorama name {}", nameFile, e);
            }
        }
        return new BuiltinSource(folder, customName);
    }

    public String folderName() {
        String name = folder.getFileName().toString();
        return name.endsWith("/") ? name.substring(0, name.length() - 1) : name;
    }

    @Override
    public Component name() {
        return Component.literal(customName != null ? customName : folderName());
    }

    @Override
    public PanoramaCategory category() {
        return PanoramaCategory.BUILTIN;
    }

    @Override
    public String id() {
        return "builtin:" + folderName();
    }

    @Override
    public InputStream openSide(int side) throws IOException {
        return Files.newInputStream(folder.resolve("panorama_" + side + ".png"));
    }

    @Override
    public Component info() {
        return Component.translatable("panorama-manager.info.builtin");
    }
}
