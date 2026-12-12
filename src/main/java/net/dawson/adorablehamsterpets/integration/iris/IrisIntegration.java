package net.dawson.adorablehamsterpets.integration.iris;

import net.dawson.adorablehamsterpets.platform.Platform;
import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.dawson.adorablehamsterpets.client.render.HamsterPBRTexture;
import net.irisshaders.iris.pbr.TextureTracker;
import net.irisshaders.iris.pbr.loader.PBRTextureLoaderRegistry;
import java.util.function.Consumer;

/**
 * Safely manages the integration between Adorable Hamster Pets and Iris Shaders.
 */
public class IrisIntegration {
    private static Consumer<HamsterPBRTexture> textureTracker = texture -> {};

    /**
     * Called during client initialization.
     * Safely checks for the Iris mod before attempting to execute any Iris-specific code.
     */
    public static void init() {
        if (Platform.isModLoaded("iris")) {
            try {
                textureTracker = IrisWrapper.registerPbrLoader();
                AdorableHamsterPets.LOGGER.info("[AHP] Successfully integrated with Iris PBR registry.");
            } catch (Throwable t) {
                AdorableHamsterPets.LOGGER.error("[AHP] Failed to integrate with Iris PBR registry.", t);
            }
        }
    }

    public static void trackTexture(HamsterPBRTexture texture) {
        textureTracker.accept(texture);
    }

    /**
     * Inner wrapper class to prevent Java from attempting to load Iris API classes
     * if the mod is not installed, which would cause a NoClassDefFoundError crash.
     */
    private static class IrisWrapper {
        static Consumer<HamsterPBRTexture> registerPbrLoader() {
            TextureTracker tracker = TextureTracker.INSTANCE;
            PBRTextureLoaderRegistry.INSTANCE.<HamsterPBRTexture>register(HamsterPBRTexture.class,
                    (texture, resourceManager, consumer) -> {
                        consumer.acceptNormalTexture(texture.normal());
                        consumer.acceptSpecularTexture(texture.specular());
                    });
            // Iris only tracks resource-backed textures automatically.
            return texture -> tracker.trackTexture(texture.base().textureView().texture(), texture);
        }
    }
}
