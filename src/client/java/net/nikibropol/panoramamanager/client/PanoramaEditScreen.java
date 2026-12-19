package net.nikibropol.panoramamanager.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class PanoramaEditScreen extends Screen {
    private final Screen parent;
    private final PanoramaGalleryScreen gallery;
    private final FolderSource source;
    private String nameText;

    public PanoramaEditScreen(Screen parent, PanoramaGalleryScreen gallery, FolderSource source) {
        super(Component.translatable("panorama-manager.edit.title"));
        this.parent = parent;
        this.gallery = gallery;
        this.source = source;
        this.nameText = source.name().getString();
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 100;

        StringWidget title = new StringWidget(this.title, this.font);
        title.setPosition((this.width - title.getWidth()) / 2, 15);
        this.addRenderableWidget(title);

        StringWidget nameLabel = new StringWidget(Component.translatable("panorama-manager.edit.name"), this.font);
        nameLabel.setPosition(left, 40);
        this.addRenderableWidget(nameLabel);

        EditBox nameBox = new EditBox(this.font, left, 52, 200, 20, Component.translatable("panorama-manager.edit.name"));
        nameBox.setMaxLength(64);
        nameBox.setValue(nameText);
        nameBox.setHint(Component.literal(source.folderName()));
        nameBox.setResponder(text -> nameText = text);
        this.addRenderableWidget(nameBox);
        this.setInitialFocus(nameBox);

        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.edit.open_folder"),
                        button -> PanoramaStorage.openFolder(source.folder()))
                .bounds(left, 80, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.edit.delete"), button -> confirmDelete())
                .bounds(left, 104, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.edit.save"), button -> save())
                .bounds(this.width / 2 - 102, this.height - 28, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(this.width / 2 + 2, this.height - 28, 100, 20).build());
    }

    private void save() {
        PanoramaStorage.rename(source, nameText);
        gallery.reload();
        gallery.openList();
    }

    private void confirmDelete() {
        this.minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) {
                PanoramaStorage.delete(source);
                gallery.reload();
                gallery.openList();
            } else {
                this.minecraft.gui.setScreen(this);
            }
        },
                Component.translatable("panorama-manager.delete.title"),
                Component.translatable("panorama-manager.delete.message", source.name()),
                Component.translatable("panorama-manager.delete.confirm"),
                CommonComponents.GUI_CANCEL));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && this.getFocused() instanceof EditBox) {
            save();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
