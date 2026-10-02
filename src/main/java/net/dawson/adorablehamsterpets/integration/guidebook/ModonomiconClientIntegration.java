package net.dawson.adorablehamsterpets.integration.guidebook;

import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.data.BookDataManager;
import net.minecraft.network.chat.Component;

@net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
public final class ModonomiconClientIntegration {
    private ModonomiconClientIntegration() {}

    public static void init() {
        GuidebookIntegration.setOpener(player -> {
            var book = BookDataManager.get().getBook(GuidebookIntegration.BOOK_ID);
            if (book == null) {
                player.sendOverlayMessage(Component.translatable("message.adorablehamsterpets.guidebook_not_loaded"));
                return;
            }
            BookGuiManager.get().openBook(BookAddress.defaultFor(book));
        });
    }
}
