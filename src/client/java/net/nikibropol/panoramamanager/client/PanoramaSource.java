package net.nikibropol.panoramamanager.client;

import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.InputStream;

public interface PanoramaSource {
    Component name();
    PanoramaCategory category();
    String id();
    InputStream openSide(int side) throws IOException;
    Component info();
}
