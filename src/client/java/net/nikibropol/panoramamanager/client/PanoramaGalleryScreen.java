package net.nikibropol.panoramamanager.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.util.ArrayList;
import java.util.List;

public class PanoramaGalleryScreen extends Screen {
    private static final long PREVIEW_DELAY = 10;
    private static final int RENAMING_TINT = 0x804A90FF;

    private final Screen lastScreen;
    private List<PanoramaSource> allPanoramas;
    private List<PanoramaSource> panoramas;
    private PanoramaCategory category = PanoramaCategory.ALL;
    private int index;
    private PanoramaSource original;
    private int previewedIndex = -1;
    private long lastSelectTime;
    private boolean previewMode = false;
    private boolean renaming = false;
    private String renameText = "";
    private SpriteIconButton renameButton;

    public PanoramaGalleryScreen(Screen lastScreen) {
        super(Component.translatable("panorama-manager.gallery.title"));
        this.lastScreen = lastScreen;
        this.allPanoramas = PanoramaStorage.list();
        filter();
        this.original = PanoramaStorage.getCurrent();
        this.index = PanoramaStorage.indexOf(this.panoramas, PanoramaStorage.currentId());
        if (this.index == -1) {
            this.index = 0;
        }
        if (!this.panoramas.isEmpty()) {
            PanoramaStorage.apply(panoramas.get(index));
            previewedIndex = index;
        }
    }

    @Override
    protected void init() {
        renameButton = null;
        if (previewMode) {
            return;
        }

        // Up
        SpriteIconButton previewButton = iconButton("panorama-manager.gallery.preview", "icon/preview", button -> setPreviewMode(true));
        previewButton.setPosition(4, 4);
        previewButton.setTooltip(Tooltip.create(Component.translatable("panorama-manager.gallery.preview.tooltip",
                PanoramaManagerClient.TOGGLE_UI.getTranslatedKeyMessage())));
        this.addRenderableWidget(previewButton);

        this.addRenderableWidget(
                CycleButton.builder(PanoramaCategory::displayName, category)
                        .withValues(PanoramaCategory.values())
                        .create(this.width / 2 - 75, 4, 150, 20,
                                Component.translatable("panorama-manager.gallery.category"),
                                (button, value) -> changeCategory(value)));

        Button closeButton = Button.builder(Component.literal("X"), button -> cancel())
                .bounds(this.width - 24, 4, 20, 20)
                .tooltip(Tooltip.create(Component.translatable("panorama-manager.gallery.cancel")))
                .build();
        this.addRenderableWidget(closeButton);

        // Center
        if (panoramas.isEmpty()) {
            StringWidget empty = new StringWidget(Component.translatable("panorama-manager.gallery.empty"), this.font);
            empty.setPosition((this.width - empty.getWidth()) / 2, this.height / 2 - 4);
            this.addRenderableWidget(empty);
        } else {
            addNameRow();

            this.addRenderableWidget(Button.builder(Component.literal("<"), button -> select(index - 1))
                    .bounds(10, this.height / 2 - 10, 20, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal(">"), button -> select(index + 1))
                    .bounds(this.width - 30, this.height / 2 - 10, 20, 20).build());
        }

        // Bottom
        Button applyButton = Button.builder(Component.translatable("panorama-manager.gallery.apply"), button -> {
                    PanoramaStorage.apply(panoramas.get(index));
                    PanoramaStorage.save(panoramas.get(index));
                    this.minecraft.gui.setScreen(this.lastScreen);
                })
                .bounds(this.width / 2 - 133, this.height - 28, 86, 20).build();
        applyButton.active = !panoramas.isEmpty();
        this.addRenderableWidget(applyButton);

        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.gallery.default"), button -> {
                    PanoramaStorage.resetToDefault();
                    PanoramaStorage.clearSaved();
                    this.minecraft.gui.setScreen(this.lastScreen);
                })
                .bounds(this.width / 2 - 43, this.height - 28, 86, 20).build());

        Button listButton = Button.builder(Component.translatable("panorama-manager.list.open"), button -> openList())
                .bounds(this.width / 2 + 47, this.height - 28, 86, 20).build();
        listButton.active = !panoramas.isEmpty();
        this.addRenderableWidget(listButton);

        SpriteIconButton folderButton = iconButton("panorama-manager.gallery.open_folder", "icon/folder",
                button -> PanoramaStorage.openFolder(PanoramaStorage.getRoot()));
        folderButton.setPosition(this.width - 24, this.height - 28);
        this.addRenderableWidget(folderButton);
    }

    private void addNameRow() {
        PanoramaSource source = panoramas.get(index);
        FolderSource editable = source instanceof FolderSource folderSource ? folderSource : null;
        if (editable == null) {
            renaming = false;
        }

        int buttonsWidth = editable != null ? 4 + 20 + 2 + 20 : 0;
        int maxNameWidth = this.width - 80 - buttonsWidth;

        EditBox nameBox = null;
        StringWidget label = null;
        int nameWidth;
        if (renaming) {
            nameWidth = Math.min(200, maxNameWidth);
            nameBox = new EditBox(this.font, 0, 28, nameWidth, 20, Component.translatable("panorama-manager.gallery.rename"));
            nameBox.setMaxLength(64);
            nameBox.setValue(renameText);
            nameBox.setHint(Component.literal(editable.folderName()));
            nameBox.setResponder(text -> renameText = text);
        } else {
            label = new StringWidget(source.name(), this.font);
            label.setMaxWidth(maxNameWidth);
            nameWidth = label.getWidth();
        }

        int startX = (this.width - nameWidth - buttonsWidth) / 2;
        if (nameBox != null) {
            nameBox.setX(startX);
            this.addRenderableWidget(nameBox);
            this.setInitialFocus(nameBox);
        } else {
            label.setPosition(startX, 34);
            this.addRenderableWidget(label);
        }

        if (editable == null) {
            return;
        }

        renameButton = iconButton("panorama-manager.gallery.rename", "icon/rename", button -> {
            if (renaming) {
                finishRename();
            } else {
                startRename();
            }
        });
        renameButton.setPosition(startX + nameWidth + 4, 28);
        this.addRenderableWidget(renameButton);

        SpriteIconButton deleteButton = iconButton("panorama-manager.gallery.delete", "icon/delete", button -> confirmDelete(editable));
        deleteButton.setPosition(startX + nameWidth + 26, 28);
        this.addRenderableWidget(deleteButton);
    }

    private SpriteIconButton iconButton(String key, String sprite, Button.OnPress onPress) {
        SpriteIconButton button = SpriteIconButton.builder(Component.translatable(key), onPress, true)
                .size(20, 20)
                .sprite(PanoramaManager.id(sprite), 15, 15)
                .build();
        button.setTooltip(Tooltip.create(Component.translatable(key)));
        return button;
    }

    private void filter() {
        if (category == PanoramaCategory.ALL) {
            panoramas = allPanoramas;
            return;
        }
        panoramas = new ArrayList<>();
        for (PanoramaSource source : allPanoramas) {
            if (source.category() == category) {
                panoramas.add(source);
            }
        }
    }

    private void changeCategory(PanoramaCategory newCategory) {
        renaming = false;
        // Remember selected panorama
        PanoramaSource shown = panoramas.isEmpty() ? null : panoramas.get(index);

        category = newCategory;
        filter();

        // Check panoramas in new category
        int newIndex = shown == null ? -1 : PanoramaStorage.indexOf(panoramas, shown.id());
        index = newIndex == -1 ? 0 : newIndex;

        // Reload panoramas
        previewedIndex = -1;
        lastSelectTime = Util.getMillis();
        this.rebuildWidgets();
    }

    void reload() {
        String keepId = panoramas.isEmpty() ? null : panoramas.get(index).id();
        boolean wasPreviewed = previewedIndex == index;

        allPanoramas = PanoramaStorage.list();
        filter();

        if (original != null && PanoramaStorage.indexOf(allPanoramas, original.id()) == -1) {
            original = null;
        }

        int newIndex = keepId == null ? -1 : PanoramaStorage.indexOf(panoramas, keepId);
        if (newIndex != -1) {
            index = newIndex;
            previewedIndex = wasPreviewed ? newIndex : -1;
        } else {
            index = panoramas.isEmpty() ? 0 : Math.min(index, panoramas.size() - 1);
            previewedIndex = -1;
            lastSelectTime = Util.getMillis();
        }
        this.rebuildWidgets();
    }

    void openList() {
        renaming = false;
        this.minecraft.gui.setScreen(new PanoramaListScreen(this, panoramas, index));
    }

    private void startRename() {
        renaming = true;
        renameText = panoramas.get(index).name().getString();
        this.rebuildWidgets();
    }

    private void finishRename() {
        renaming = false;
        if (panoramas.get(index) instanceof FolderSource source) {
            PanoramaStorage.rename(source, renameText);
        }
        reload();
    }

    private void cancelRename() {
        renaming = false;
        this.rebuildWidgets();
    }

    private void confirmDelete(FolderSource source) {
        renaming = false;
        this.minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) {
                PanoramaStorage.delete(source);
                reload();
            }
            this.minecraft.gui.setScreen(this);
        },
                Component.translatable("panorama-manager.delete.title"),
                Component.translatable("panorama-manager.delete.message", source.name()),
                Component.translatable("panorama-manager.delete.confirm"),
                Component.translatable("panorama-manager.gallery.cancel")));
    }

    private void setPreviewMode(boolean preview) {
        renaming = false;
        previewMode = preview;
        this.rebuildWidgets();
    }

    private void cancel() {
        if (original == null) {
            PanoramaStorage.resetToDefault();
        } else {
            PanoramaStorage.apply(original);
        }
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        this.extractPanorama(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractRenamingTint(graphics);
    }
*///?} else {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        this.extractPanorama(graphics, a);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        extractRenamingTint(graphics);
    }
    //?}

    private void extractRenamingTint(GuiGraphicsExtractor graphics) {
        if (renaming && renameButton != null) {
            graphics.fill(renameButton.getX(), renameButton.getY(),
                    renameButton.getX() + renameButton.getWidth(), renameButton.getY() + renameButton.getHeight(),
                    RENAMING_TINT);
        }
    }

    void select(int newIndex) {
        if (this.panoramas.isEmpty()) {
            return;
        }
        renaming = false;
        index = Math.floorMod(newIndex, panoramas.size());
        lastSelectTime = Util.getMillis();
        this.rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (renaming) {
            if (event.isConfirmation()) {
                finishRename();
                return true;
            }
            return super.keyPressed(event);
        }
        if (PanoramaManagerClient.TOGGLE_UI.matches(event)) {
            setPreviewMode(!previewMode);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (previewMode) {
            setPreviewMode(false);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        if (previewMode) {
            setPreviewMode(false);
            return;
        }
        if (renaming) {
            cancelRename();
            return;
        }
        cancel();
    }

    @Override
    public void tick() {
        super.tick();
        if (panoramas.isEmpty()) {
            return;
        }
        if (index != previewedIndex && Util.getMillis() - lastSelectTime >= PREVIEW_DELAY) {
            PanoramaStorage.applyAsync(panoramas.get(index));
            previewedIndex = index;
        }
    }
}
