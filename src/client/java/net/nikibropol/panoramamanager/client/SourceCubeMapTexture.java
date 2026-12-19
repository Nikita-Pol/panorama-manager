package net.nikibropol.panoramamanager.client;

import com.mojang.blaze3d.platform.NativeImage;
//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.CubemapTextureProvider;
*///?} else {
import net.minecraft.client.renderer.texture.CubeMapTexture;
//?}
import net.minecraft.client.renderer.texture.MipmapStrategy;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;

//? if >=26.4 {
/*public class SourceCubeMapTexture extends CubemapTextureProvider {
*///?} else {
public class SourceCubeMapTexture extends CubeMapTexture {
    //?}
    private static final int[] SIDES = {1, 3, 5, 4, 0, 2};

    private final PanoramaSource source;
    private TextureContents preloaded;

    //? if >=26.4 {
    /*public SourceCubeMapTexture(PanoramaSource source) {
     *///?} else {
    public SourceCubeMapTexture(Identifier resourceId, PanoramaSource source) {
        super(resourceId);
        //?}
        this.source = source;
    }

    public static TextureContents loadStacked(PanoramaSource source) throws IOException {


        try (InputStream firstIn = source.openSide(SIDES[0]); NativeImage first = NativeImage.read(firstIn)) {
            int width = first.getWidth();
            int height = first.getHeight();
            NativeImage stackedImage = new NativeImage(width, height * 6, false);
            first.copyRect(stackedImage, 0, 0, 0, 0, width, height, false, true);

            for (int i = 1; i < 6; i++) {
                try (InputStream partIn = source.openSide(SIDES[i]); NativeImage part = NativeImage.read(partIn)) {
                    if (part.getWidth() != width || part.getHeight() != height) {
                        throw new IOException("Image dimensions of cubemap '" + source.id() + "' sides do not match: part 0 is "
                                + width + "x" + height + ", but part " + i + " is " + part.getWidth() + "x" + part.getHeight());
                    }

                    part.copyRect(stackedImage, 0, 0, 0, i * height, width, height, false, true);
                }
            }

            return new TextureContents(stackedImage, new TextureMetadataSection(true, false, MipmapStrategy.MEAN, 0.0F));
        }
    }

    //? if >=26.4 {
    /*@Override
    public TextureContents prepareState(final ResourceManager resourceManager, final Identifier location) throws IOException {
    *///?} else {
    @Override
    public TextureContents loadContents(final ResourceManager resourceManager) throws IOException {
        //?}
        if (preloaded != null) {
            TextureContents result = preloaded;
            preloaded = null;
            return result;
        }
        return loadStacked(source);
    }

    public void setPreloaded(TextureContents contents) {
        this.preloaded = contents;
    }
}

