package net.nikibropol.panoramamanager.client;

import net.minecraft.network.chat.Component;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public record FolderSource(Path folder, String customName, Instant captured) implements PanoramaSource {
    public static final String NAME_FILE = "name.txt";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault());

    public static FolderSource load(Path folder) {
        String customName = null;
        Path nameFile = folder.resolve(NAME_FILE);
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

        Instant captured = null;
        try {
            captured = Files.getLastModifiedTime(folder.resolve("panorama_0.png")).toInstant();
        } catch (IOException ignored) {
        }

        return new FolderSource(folder, customName, captured);
    }

    public String folderName() {
        return folder.getFileName().toString();
    }

    @Override
    public Component name() {
        return Component.literal(customName != null ? customName : folderName());
    }

    @Override
    public PanoramaCategory category() {
        return PanoramaCategory.MINE;
    }

    @Override
    public String id() {
        return "mine:" + folderName();
    }

    @Override
    public InputStream openSide(int side) throws IOException {
        return Files.newInputStream(folder.resolve("panorama_" + side + ".png"));
    }

    @Override
    public Component info() {
        if (captured == null) {
            return Component.empty();
        }
        return Component.translatable("panorama-manager.info.captured", DATE_FORMAT.format(captured));
    }
}
