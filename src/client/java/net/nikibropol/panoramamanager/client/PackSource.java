package net.nikibropol.panoramamanager.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
//? if >=26.3 {
/*import java.util.stream.Stream;
*///?}
public record PackSource(Pack pack, boolean enabled) implements PanoramaSource {
    public static byte[] readSide(Pack pack, int side) throws IOException {
        Identifier id = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_" + side + ".png");
        //? if >=26.3 {
    /*try (Stream<PackResources> all = pack.open()) {
        byte[] result = null;
        for (PackResources resources : (Iterable<PackResources>) all::iterator) {
            IoSupplier<InputStream> supplier = resources.getResource(PackType.CLIENT_RESOURCES, id);
            if (supplier != null) {
                try (InputStream in = supplier.get()) {
                    result = in.readAllBytes();
                }
           }
       }
      return result;
}
*///?} else {
        try (PackResources resources = pack.open()) {
            IoSupplier<InputStream> supplier = resources.getResource(PackType.CLIENT_RESOURCES, id);
            if(supplier == null)
                return null;
            try (InputStream in = supplier.get()) {
                return in.readAllBytes();
            }
        }
//?}
    }

    @Override
    public Component name() {
        if("vanilla".equals(pack.getId())){
            return Component.translatable("panorama-manager.source.vanilla");
        }
        else if(FabricLoader.getInstance().isModLoaded(pack.getId())){
            return Component.literal(FabricLoader.getInstance().getModContainer(pack.getId())
                    .map(mod -> mod.getMetadata().getName()).orElse(pack.getId()));
        }
        else
            return pack.getTitle();
    }

    @Override
    public PanoramaCategory category() {
        if("vanilla".equals(pack.getId())){
            return PanoramaCategory.VANILLA;
        }
        else if(FabricLoader.getInstance().isModLoaded(pack.getId())){
            return PanoramaCategory.MOD;
        }
        else
            return PanoramaCategory.RESOURCE_PACK;
    }

    @Override
    public String id() {
        return "pack:" + pack.getId();
    }

    @Override
    public InputStream openSide(int side) throws IOException {
        byte[] bytes = readSide(pack, side);
        if (bytes == null) {
            throw new FileNotFoundException("panorama_" + side + ".png");
        }
        return new ByteArrayInputStream(bytes);
    }
    @Override
    public Component info() {
        if (!enabled) {
            return Component.translatable("panorama-manager.info.disabled", pack.getDescription());
        }
        return pack.getDescription();
    }
}
