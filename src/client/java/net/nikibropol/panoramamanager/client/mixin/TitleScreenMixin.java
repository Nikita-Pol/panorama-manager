package net.nikibropol.panoramamanager.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.nikibropol.panoramamanager.client.PanoramaGalleryScreen;
import net.nikibropol.panoramamanager.client.PanoramaManagerClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private static boolean panoramamanager$hidden = false;

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
//? if >=26.4 {
    /*private void panoramamanager$hideRenders(GuiGraphicsExtractor graphics, CallbackInfo ci) {
     *///?} else {
    private void panoramamanager$hideRenders(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
//?}
        if(panoramamanager$hidden) {
            //? if >=26.4 {
            /*this.extractPanorama(graphics);
             *///?} else {
            this.extractPanorama(graphics, a);
            //?}
            ci.cancel();
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void panoramamanager$onInit(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(Component.translatable("panorama-manager.gallery.open"),
                        button -> this.minecraft.gui.setScreen(new PanoramaGalleryScreen(this)))
                .bounds(4, 4, 100, 20).build());
        panoramamanager$applyVisibility();
    }
    @Override
    public boolean keyPressed(KeyEvent event) {
        if(PanoramaManagerClient.TOGGLE_UI.matches(event)) {
            panoramamanager$hidden  = !panoramamanager$hidden;

            panoramamanager$applyVisibility();
            return true;
        }
        return super.keyPressed(event);
    }


    @Unique private void panoramamanager$applyVisibility() {
        for (GuiEventListener listener : this.children()) {
            if(listener instanceof AbstractWidget widget) {
                //? if >=26.4 {
                /*widget.setVisible(!panoramamanager$hidden);
                 *///?} else {
                widget.visible = !panoramamanager$hidden;
                //?}
            }
        }
    }
}
