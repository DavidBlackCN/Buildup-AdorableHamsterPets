package net.dawson.adorablehamsterpets.integration.guidebook;

import com.google.gson.JsonParser;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.BookCommand;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.HashSet;

/** Called by datagen only when Modonomicon is installed. All pages use its actual codecs. */
public final class ModonomiconBookValidation {
    private ModonomiconBookValidation() {}

    public static void validate(ResourceManager resources, HolderLookup.Provider registries) {
        String prefix = "modonomicon/books/hamster_tips_guide_book/";
        var categories = new HashSet<Identifier>();
        var entries = new java.util.ArrayList<BookEntry>();
        int pages = 0;
        try {
            var files = resources.listResources(prefix.substring(0, prefix.length() - 1), id -> id.getNamespace().equals("adorablehamsterpets") && id.getPath().endsWith(".json"));
            for (var file : files.entrySet()) {
                String path = file.getKey().getPath().substring(prefix.length());
                try (var reader = file.getValue().openAsReader()) {
                    var json = JsonParser.parseReader(reader).getAsJsonObject();
                    if (path.equals("book.json")) {
                        Book.fromJson(GuidebookIntegration.BOOK_ID, json, registries);
                    } else if (path.startsWith("categories/")) {
                        var id = Identifier.fromNamespaceAndPath("adorablehamsterpets", path.substring(11, path.length() - 5));
                        categories.add(BookCategory.fromJson(id, json, registries).getId());
                    } else if (path.startsWith("entries/")) {
                        var entry = BookEntry.fromJson(json, registries);
                        entries.add(entry);
                        var pageIds = new HashSet<String>();
                        for (var page : entry.getPages()) {
                            if (!pageIds.add(page.getId())) throw new IllegalStateException("Duplicate page id: " + file.getKey());
                            pages++;
                        }
                        for (var page : json.getAsJsonArray("pages")) {
                            for (var key : new String[]{"recipe_id_1", "recipe_id_2"}) {
                                if (page.getAsJsonObject().has(key)) {
                                    var recipe = Identifier.parse(page.getAsJsonObject().get(key).getAsString());
                                    registries.lookupOrThrow(Registries.RECIPE).getOrThrow(ResourceKey.create(Registries.RECIPE, recipe));
                                }
                            }
                        }
                    } else if (path.startsWith("commands/")) {
                        BookCommand.fromJson(Identifier.fromNamespaceAndPath("adorablehamsterpets", path.substring(9, path.length() - 5)), json);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read guidebook", e);
        }
        if (categories.size() != 7 || entries.size() != 36 || pages != 146) {
            throw new IllegalStateException("Incomplete guidebook: " + categories.size() + "/" + entries.size() + "/" + pages);
        }
        for (var entry : entries) {
            if (!categories.contains(entry.getCategoryId())) throw new IllegalStateException("Unknown category: " + entry.getCategoryId());
        }
        var macros = ModonomiconIntegration.macros();
        if (macros.size() != 12) throw new IllegalStateException("Incomplete guidebook macros");
        if (macros.values().stream().anyMatch(value -> value.contains("<t>"))) {
            throw new IllegalStateException("Unsupported translation markup in guidebook macros");
        }
        LoggerFactory.getLogger(ModonomiconBookValidation.class).info("Validated Modonomicon book: {} categories, {} entries, {} pages", categories.size(), entries.size(), pages);
    }
}
