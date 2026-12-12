package net.dawson.adorablehamsterpets.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dawson.adorablehamsterpets.integration.iris.IrisIntegration;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** Owns the generated textures and their source pixels for the texture dump command. */
public record HamsterPBRTexture(Layer base, Layer normal, Layer specular) {
    public HamsterPBRTexture(Identifier id, NativeImage image, NativeImage normal, NativeImage specular) {
        this(new Layer(id, image), new Layer(id.withSuffix("_n"), normal), new Layer(id.withSuffix("_s"), specular));
    }

    public void register(TextureManager manager) {
        try {
            normal.register(manager);
            specular.register(manager);
            base.register(manager);
            IrisIntegration.trackTexture(this);
        } catch (RuntimeException e) {
            release(manager);
            throw e;
        }
    }

    public void release(TextureManager manager) {
        base.release(manager);
        normal.release(manager);
        specular.release(manager);
    }

    // Iris may discard its PBR cache independently. Give it a non-owning handle.
    public static final class Layer implements TextureHandle {
        private final Identifier id;
        private final NativeImage pixels;
        private TextureResources resources;

        private Layer(Identifier id, NativeImage pixels) {
            this.id = id;
            this.pixels = pixels;
        }

        private void register(TextureManager manager) {
            resources = TextureResources.from2dImage(id::toString, pixels);
            manager.registerProvider(id, new ExternalTextureProvider(resources));
        }

        private void release(TextureManager manager) {
            if (resources != null) {
                manager.release(id);
                // ExternalTextureProvider leaves the underlying GPU resources to its owner.
                resources.close();
            }
            pixels.close();
        }

        public Identifier id() {
            return id;
        }

        public NativeImage pixels() {
            return pixels;
        }

        @Override
        public GpuTextureView textureView() {
            return resources.textureView();
        }

        @Override
        public GpuSampler sampler() {
            return resources.sampler();
        }
    }
}
