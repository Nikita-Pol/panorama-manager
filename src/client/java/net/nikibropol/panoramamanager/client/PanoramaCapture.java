package net.nikibropol.panoramamanager.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.File;

public final class PanoramaCapture {
    // Size each side is rendered at. 1024 = fastest; 2048 with DOWNSCALE = 2 = smoother edges but slower.
    private static final int RENDER_SIZE = 1024;
    // How many times the rendered image is shrunk before saving (1 = not at all). RENDER_SIZE must divide by it.
    private static final int DOWNSCALE = 1;

    private PanoramaCapture() {
    }

    // Captures 6 sides as panorama_0.png ... panorama_5.png into the folder and returns a chat message.
    public static Component capture(Minecraft client, File folder) {
        LocalPlayer player = client.player;
        Window window = client.getWindow();
        RenderTarget target = client.gameRenderer.mainRenderTarget();
        Camera camera = client.gameRenderer.mainCamera();

        // Remember every change, so the finally block can restore it
        int oldWidth = window.getWidth();
        int oldHeight = window.getHeight();
        float xRot = player.getXRot();
        float yRot = player.getYRot();
        float xRotO = player.xRotO;
        float yRotO = player.yRotO;

        client.gameRenderer.setRenderBlockOutline(false);

        try {
            folder.mkdirs();
            camera.enablePanoramicMode();
            window.setWidth(RENDER_SIZE);
            window.setHeight(RENDER_SIZE);
            target.resize(RENDER_SIZE, RENDER_SIZE);

            for (int i = 0; i < 6; i++) {
                // Same side order as vanilla: front, right, back, left, up, down
                switch (i) {
                    case 0 -> rotate(player, yRot, 0.0F);
                    case 1 -> rotate(player, (yRot + 90.0F) % 360.0F, 0.0F);
                    case 2 -> rotate(player, (yRot + 180.0F) % 360.0F, 0.0F);
                    case 3 -> rotate(player, (yRot - 90.0F) % 360.0F, 0.0F);
                    case 4 -> rotate(player, yRot, -90.0F);
                    default -> rotate(player, yRot, 90.0F);
                }

                client.gameRenderer.update(DeltaTracker.ONE);
                client.gameRenderer.extract(DeltaTracker.ONE, true);
                //? if >=26.3 {
                /*client.gameRenderer.renderLevel();
                *///?} else {
                client.gameRenderer.renderLevel(DeltaTracker.ONE);
                //?}

                File file = new File(folder, "panorama_" + i + ".png");
                Screenshot.takeScreenshot(target, DOWNSCALE, image -> Util.ioPool().execute(() -> {
                    // try (image) frees the image memory after writing
                    try (NativeImage img = image) {
                        img.writeToFile(file);
                    } catch (Exception e) {
                        PanoramaManager.LOGGER.warn("Couldn't save panorama side {}", file, e);
                    }
                }));
            }

            Component name = Component.literal(folder.getName())
                    .withStyle(ChatFormatting.UNDERLINE)
                    .withStyle(s -> s.withClickEvent(new ClickEvent.OpenFile(folder.getAbsoluteFile())));
            return Component.translatable("panorama-manager.capture.success", name);
        } catch (Exception e) {
            PanoramaManager.LOGGER.error("Couldn't capture panorama", e);
            return Component.translatable("panorama-manager.capture.failure", e.getMessage());
        } finally {
            player.setXRot(xRot);
            player.setYRot(yRot);
            player.xRotO = xRotO;
            player.yRotO = yRotO;
            client.gameRenderer.setRenderBlockOutline(true);
            window.setWidth(oldWidth);
            window.setHeight(oldHeight);
            target.resize(oldWidth, oldHeight);
            camera.disablePanoramicMode();
        }
    }

    private static void rotate(LocalPlayer player, float yRot, float xRot) {
        player.setYRot(yRot);
        player.setXRot(xRot);
        // Also set the "previous tick" rotation so the frame is not interpolated between two directions
        player.yRotO = player.getYRot();
        player.xRotO = player.getXRot();
    }
}
