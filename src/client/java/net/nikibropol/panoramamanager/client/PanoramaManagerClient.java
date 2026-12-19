package net.nikibropol.panoramamanager.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.nikibropol.panoramamanager.PanoramaManager;

import java.io.File;

public class PanoramaManagerClient implements ClientModInitializer {
	public static KeyMapping.Category panoramaManagerCategory;
	public static KeyMapping TOGGLE_UI;
	public static KeyMapping TAKE_PANORAMA;
	@Override
	public void onInitializeClient() {
		panoramaManagerCategory = KeyMapping.Category.register(PanoramaManager.id("assets/panorama-manager"));
		TOGGLE_UI = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.panorama-manager.toggle_ui", InputConstants.getKey("key.keyboard.f1").getValue(), panoramaManagerCategory));
		TAKE_PANORAMA = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.panorama-manager.take_panorama", InputConstants.getKey("key.keyboard.f7").getValue(), panoramaManagerCategory));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TAKE_PANORAMA.consumeClick()) {
				if(client.player == null || client.level == null)
					return;
				File destinationFolder = new File(client.gameDirectory, "panoramas/" + Util.getFilenameFormattedDateTime());
				destinationFolder.mkdirs();
				Component result = PanoramaCapture.capture(client, destinationFolder);
				client.showDebugChat(result);
			}
		});
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> PanoramaStorage.loadSaved());
	}

}