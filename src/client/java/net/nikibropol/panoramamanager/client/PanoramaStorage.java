package net.nikibropol.panoramamanager.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.CubemapTextureProvider;
*///?} else {
import net.minecraft.client.renderer.texture.CubeMapTexture;
 //?}
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.util.Util;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public final class PanoramaStorage {

    private static final Identifier ID = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");
    private static PanoramaSource current = null;
    private static int requestCounter = 0;
    private static final String VANILLA_LOCATION = "assets/minecraft/textures/gui/title/background";
    private static List<PanoramaSource> modPanoramas = null;

    private PanoramaStorage() {
    }

    public static String currentId() {
        // Our panorama
        if (current != null) {
            return current.id();
        }
        // Default
        Identifier panorama0 = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_0.png");
        return Minecraft.getInstance().getResourceManager()
                .getResource(panorama0)
                .map(resource -> "pack:" + resource.sourcePackId())
                .orElse(null);
    }

    public static int indexOf(List<PanoramaSource> list, String id) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public static Path getRoot() {

        return Minecraft.getInstance().gameDirectory.toPath().resolve("panoramas");
    }

    public static boolean isValid(Path folder) {
        for (int i = 0; i < 6; i++){
            if(!Files.exists(folder.resolve("panorama_" + i + ".png")))
                return false;
        }
        return true;
    }

    private static List<PanoramaSource> listMine() {
        if(!Files.isDirectory(getRoot()))
            return List.of();
        try (Stream<Path> stream = Files.list(getRoot())) {
            return stream
                    .filter(Files::isDirectory)
                    .filter(PanoramaStorage::isValid)
                    .sorted(Comparator.reverseOrder())
                    .<PanoramaSource>map(FolderSource::load)
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }
    private static List<PanoramaSource> listBuiltin() {
        Path root = FabricLoader.getInstance().getModContainer(PanoramaManager.MOD_ID)
                .flatMap(mod -> mod.findPath("assets/" + PanoramaManager.MOD_ID + "/panoramas"))
                .orElse(null);
        if (root == null || !Files.isDirectory(root)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(root)) {
            return stream
                    .filter(Files::isDirectory)
                    .filter(PanoramaStorage::isValid)
                    .sorted(Comparator.comparing(Path::toString))
                    .<PanoramaSource>map(BuiltinSource::load)
                    .toList();
        } catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't list built-in panoramas", e);
            return List.of();
        }
    }

    private static List<PanoramaSource> listMods() {
        if (modPanoramas == null) {
            List<PanoramaSource> found = new ArrayList<>();
            for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
                String modId = mod.getMetadata().getId();
                if (modId.equals(PanoramaManager.MOD_ID) || mod.getMetadata().getType().equals("builtin")) {
                    continue;
                }
                for (Path root : mod.getRootPaths()) {
                    found.addAll(findInMod(mod, root));
                }
            }
            modPanoramas = List.copyOf(found);
        }
        return modPanoramas;
    }

    private static List<PanoramaSource> findInMod(ModContainer mod, Path root) {
        Path assets = root.resolve("assets");
        if (!Files.isDirectory(assets)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(assets)) {
            return stream
                    .filter(path -> path.endsWith("panorama_0.png"))
                    .map(Path::getParent)
                    .filter(PanoramaStorage::isValid)
                    .sorted(Comparator.comparing(Path::toString))
                    .map(folder -> ModSource.load(mod.getMetadata(), root, folder))
                    .filter(source -> !source.location().equals(VANILLA_LOCATION))
                    .<PanoramaSource>map(source -> source)
                    .toList();
        } catch (IOException | UncheckedIOException e) {
            PanoramaManager.LOGGER.warn("Couldn't search for panoramas in {}", mod.getMetadata().getId(), e);
            return List.of();
        }
    }

    private static List<PanoramaSource> listPacks(){
        List<PanoramaSource> result = new ArrayList<>();
        Collection<String> enabledIds = Minecraft.getInstance().getResourcePackRepository().getSelectedIds();
        for (Pack pack : Minecraft.getInstance().getResourcePackRepository().getAvailablePacks()) {
            try {
                if(PackSource.readSide(pack, 0) != null){
                    result.add(new PackSource(pack, enabledIds.contains(pack.getId())));
                }
            }
            catch (IOException e) {

            }
        }
        return result;
    }

    public static List<PanoramaSource> list() {
        List<PanoramaSource> packs = listPacks();
        List<PanoramaSource> result = new ArrayList<>();
        for (PanoramaSource source : packs) {
            if (source.category() == PanoramaCategory.VANILLA) {
                result.add(source);
            }
        }

        result.addAll(listBuiltin());
        result.addAll(listMine());

        for (PanoramaSource source : packs) {
            if (source.category() == PanoramaCategory.RESOURCE_PACK) {
                result.add(source);
            }
        }

        for (PanoramaSource source : packs) {
            if (source.category() == PanoramaCategory.MOD) {
                result.add(source);
            }
        }

        result.addAll(listMods());
        return result;
    }

    public static void apply(PanoramaSource source) {
        requestCounter++;
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        //? if >=26.4 {
        /*textureManager.registerProvider(ID, new SourceCubeMapTexture(source));
        textureManager.getTexture(ID);
         *///?} else {
        textureManager.registerAndLoad(ID, new SourceCubeMapTexture(ID, source));
        //?}
        current = source;
    }

    public static void resetToDefault() {
        requestCounter++;
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        //? if >=26.4 {
        /*textureManager.registerProvider(ID, new CubemapTextureProvider());
        textureManager.getTexture(ID);
         *///?} else {
        textureManager.registerAndLoad(ID, new CubeMapTexture(ID));
        //?}
        current = null;
    }

    public static void applyAsync(PanoramaSource source) {
        int request = ++requestCounter;
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return SourceCubeMapTexture.loadStacked(source);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }, Util.backgroundExecutor())
                .whenCompleteAsync((contents, error) -> {
                    if (error != null) {
                        PanoramaManager.LOGGER.warn("Couldn't load panorama {}", source.id(), error);
                        return;
                    }
                    if (request != requestCounter) {
                        contents.close();
                        return;
                    }
                    //? if >=26.4 {
                    /*SourceCubeMapTexture texture = new SourceCubeMapTexture(source);
                     *///?} else {
                    SourceCubeMapTexture texture = new SourceCubeMapTexture(ID, source);
                    //?}

                    texture.setPreloaded(contents);
                    TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                    //? if >=26.4 {
                    /*textureManager.registerProvider(ID, texture);
                    textureManager.getTexture(ID);
                     *///?} else {
                    textureManager.registerAndLoad(ID, texture);
                    //?}
                    current = source;
                }, Minecraft.getInstance());
    }

    public static PanoramaSource getCurrent() {
        return current;
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("panorama-manager.txt");
    }
    public static void save(PanoramaSource source){
        try {
        Files.writeString(configFile(), source.id());
        }
        catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't save panorama choice", e);
        }
    }
    public static void clearSaved(){
        try {
            Files.deleteIfExists(configFile());
        }
        catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't clear panorama", e);
        }
    }public static void loadSaved(){
        if(!Files.exists(configFile())){
            return;
        }
        try {
            String id = Files.readString(configFile()).trim();
            List<PanoramaSource> all = list();
            int i = indexOf(all, id);
            if (i != -1) {
                apply(all.get(i));
            }
        }
        catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't load panorama", e);
        }
    }

    private static String savedId() {
        if (!Files.exists(configFile())) {
            return null;
        }
        try {
            return Files.readString(configFile()).trim();
        } catch (IOException e) {
            return null;
        }
    }

    public static void rename(FolderSource source, String newName) {
        Path nameFile = source.folder().resolve(FolderSource.NAME_FILE);
        String name = newName.trim();
        try {
            if (name.isEmpty() || name.equals(source.folderName())) {
                Files.deleteIfExists(nameFile);
            } else {
                Files.writeString(nameFile, name);
            }
        } catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't rename panorama {}", source.id(), e);
        }
    }

    public static boolean delete(FolderSource source) {
        try (Stream<Path> files = Files.walk(source.folder())) {
            for (Path path : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        } catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't delete panorama {}", source.id(), e);
            return false;
        }

        if (current != null && current.id().equals(source.id())) {
            current = null;
        }
        if (source.id().equals(savedId())) {
            clearSaved();
        }
        return true;
    }

    public static void openFolder(Path folder) {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            PanoramaManager.LOGGER.warn("Couldn't create folder {}", folder, e);
            return;
        }
        //? if >=26.3 {
        /*com.mojang.blaze3d.Blaze3D.openPath(folder);
        *///?} else {
        Util.getPlatform().openPath(folder);
        //?}
    }
}
