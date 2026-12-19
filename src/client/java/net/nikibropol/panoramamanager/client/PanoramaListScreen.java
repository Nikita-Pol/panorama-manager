package net.nikibropol.panoramamanager.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
 *///?} else {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.resources.Identifier;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.Util;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PanoramaListScreen extends Screen {
    private static final Identifier EDIT_SPRITE = Identifier.withDefaultNamespace("world_list/join");
    private static final Identifier EDIT_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/join_highlighted");

    private final PanoramaGalleryScreen gallery;
    private final List<PanoramaSource> panoramas;
    private final int startIndex;
    private PanoramaList list;

    public PanoramaListScreen(PanoramaGalleryScreen gallery, List<PanoramaSource> panoramas, int startIndex) {
        super(Component.translatable("panorama-manager.list.title"));
        this.gallery = gallery;
        this.panoramas = panoramas;
        this.startIndex = startIndex;
    }

    @Override
    protected void init() {
        closeThumbnails();
        list = new PanoramaList();
        this.addRenderableWidget(list);

        StringWidget title = new StringWidget(this.title, this.font);
        title.setPosition((this.width - title.getWidth()) / 2, 12);
        this.addRenderableWidget(title);

        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.list.choose"), button -> choose())
                .bounds(this.width / 2 - 154, this.height - 28, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> onClose())
                .bounds(this.width / 2 + 4, this.height - 28, 150, 20).build());
    }

    private void choose() {
        PanoramaEntry selected = list.getSelected();
        if (selected != null) {
            gallery.select(selected.index);
        }
        this.minecraft.gui.setScreen(gallery);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(gallery);
    }

    @Override
    public void removed() {
        closeThumbnails();
    }

    private void closeThumbnails() {
        if (list == null) {
            return;
        }
        for (PanoramaEntry entry : list.children()) {
            if (!entry.thumbnail.isClosed()) {
                entry.thumbnail.close();
            }
        }
    }

    private static NativeImage loadThumbnail(PanoramaSource source) throws IOException {
        try (InputStream in = source.openSide(0); NativeImage full = NativeImage.read(in)) {
            NativeImage small = new NativeImage(64, 64, false);
            full.resizeSubRectTo(0, 0, full.getWidth(), full.getHeight(), small);
            return small;
        }
    }


    class PanoramaList extends ObjectSelectionList<PanoramaEntry> {
        PanoramaList() {
            super(PanoramaListScreen.this.minecraft,
                    PanoramaListScreen.this.width,
                    PanoramaListScreen.this.height - 32 - 36,
                    32, //list vertical start pos
                    36); //row height

            for (int i = 0; i < panoramas.size(); i++) {
                PanoramaEntry entry = new PanoramaEntry(i);
                addEntry(entry);
                if (i == startIndex) {
                    setSelected(entry);
                }
            }
        }

        @Override
        public int getRowWidth() {
            return 270;  // row width
        }
    }
    class PanoramaEntry extends ObjectSelectionList.Entry<PanoramaEntry> {
        final int index;
        final PanoramaSource source;
        final FaviconTexture thumbnail;

        PanoramaEntry(int index) {
            this.index = index;
            this.source = panoramas.get(index);
            this.thumbnail = FaviconTexture.forServer(Minecraft.getInstance().getTextureManager(),
                    "panorama-manager/" + source.id());
            loadThumbnailAsync();
        }

        //? if >=26.4 {
    /*@Override
    public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        int mouseX = graphics.mouseX();
    *///?} else {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            //?}
            int x = getContentX();
            int y = getContentY();

            //? if >=26.4 {
            /*graphics.blit(GuiPipeline.TEXTURED, thumbnail.textureLocation(), x, y, 0.0F, 0.0F, 32, 32, 32, 32);
             *///?} else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, thumbnail.textureLocation(), x, y, 0.0F, 0.0F, 32, 32, 32, 32);
//?}
            if (hovered && source instanceof FolderSource) {
                graphics.fill(x, y, x + 32, y + 32, 0xA0909090);
                Identifier sprite = mouseX - x < 32 ? EDIT_HIGHLIGHTED_SPRITE : EDIT_SPRITE;
                //? if >=26.4 {
                /*graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 32, 32);
                 *///?} else {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 32, 32);
                //?}
            }
            int maxWidth = list.getRowWidth() - 35 - 2;

            FormattedText nameCut = font.substrByWidth(source.name(), maxWidth);
            graphics.text(font, Language.getInstance().getVisualOrder(nameCut), x + 35, y + 1, -1);
            graphics.text(font, source.category().displayName(), x + 35, y + 12, -8355712);
            FormattedText infoCut = font.substrByWidth(source.info(), maxWidth);
            graphics.text(font, Language.getInstance().getVisualOrder(infoCut), x + 35, y + 23, -8355712);
        }

        @Override
        public Component getNarration() {
            return source.name();
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (source instanceof FolderSource folderSource && event.x() - getContentX() < 32) {
                minecraft.gui.setScreen(new PanoramaEditScreen(PanoramaListScreen.this, gallery, folderSource));
                return true;
            }
            if (doubleClick) {
                choose();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        private void loadThumbnailAsync() {
            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return loadThumbnail(source);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    }, Util.backgroundExecutor())
                    .whenCompleteAsync((image, error) -> {
                        if (error != null) {
                            PanoramaManager.LOGGER.warn("Couldn't load thumbnail for {}", source.id(), error);
                            return;
                        }
                        if (thumbnail.isClosed()) {
                            image.close();
                            return;
                        }
                        thumbnail.upload(image);
                    }, Minecraft.getInstance());
        }
    }
}
