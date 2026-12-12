package net.dawson.adorablehamsterpets.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.dawson.adorablehamsterpets.entity.custom.genetics.HamsterPaletteManager;
import net.dawson.adorablehamsterpets.entity.custom.genetics.PaletteDefinition;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ModCommands {

    /* ──────────────────────────────────────────────────────────────────────────────
     *        Suggestion Providers
     * ────────────────────────────────────────────────────────────────────────────*/

    private static final SuggestionProvider<CommandSourceStack> COUNT_SUGGESTIONS =
            SuggestLiteralString.suggestLiteral("1", "10", "100", "1000", "all_THIS_CAN_BREAK_YOUR_WORLD");

    private static final SuggestionProvider<CommandSourceStack> POSE_SUGGESTIONS =
            SuggestLiteralString.suggestLiteral("sitting", "sleeping", "idle", "none");

    private static final SuggestionProvider<CommandSourceStack> PALETTE_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        List<String> suggestions = new ArrayList<>(HamsterPaletteManager.PALETTE_REGISTRY.keySet());
        suggestions.add("none");
        return SuggestionContext.suggest(suggestions, builder);
    });

    private static final SuggestionProvider<CommandSourceStack> PATTERN_SUGGESTIONS =
            new SuggestLiteralString(HamsterPaletteManager.OVERLAY_PATTERN_NAMES).toBrigadier();

    private static final SuggestionProvider<CommandSourceStack> EYE_SUGGESTIONS =
            new SuggestLiteralString(HamsterPaletteManager.EYE_GENOTYPE_NAMES).toBrigadier();

    private static final SuggestionProvider<CommandSourceStack> AUTHOR_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        Set<String> authors = HamsterPaletteManager.PALETTE_REGISTRY.values().stream().map(PaletteDefinition::author).collect(Collectors.toSet());
        authors.add("all");
        return SuggestionContext.suggest(authors, builder);
    });

    private static final SuggestionProvider<CommandSourceStack> TIME_UNIT_SUGGESTIONS =
            SuggestLiteralString.suggestLiteral("days", "months", "years");

    private static final SuggestionProvider<CommandSourceStack> REPORT_OUTPUT_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        String remaining = builder.getRemainingLowerCase();
        if ("log".startsWith(remaining)) {
            builder.suggest("log", Component.translatable("command.adorablehamsterpets.report.suggest_log"));
        }
        if ("chat".startsWith(remaining)) {
            builder.suggest("chat", Component.translatable("command.adorablehamsterpets.report.suggest_chat"));
        }
        return builder.buildFuture();
    });

    /* ──────────────────────────────────────────────────────────────────────────────
     *        Registration
     * ────────────────────────────────────────────────────────────────────────────*/

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {

        // Create the unified root node
        LiteralArgumentBuilder<CommandSourceStack> ahpRoot = Commands.literal("ahp");
        if (net.dawson.adorablehamsterpets.integration.guidebook.GuidebookIntegration.isAvailable()) {
            ahpRoot.then(Commands.literal("give_guidebook").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                var book = new net.minecraft.world.item.ItemStack(net.dawson.adorablehamsterpets.item.ModItems.HAMSTER_GUIDE_BOOK.get());
                if (!player.getInventory().add(book)) player.drop(book, false, net.minecraft.util.Prediction.SERVER_ONLY);
                return 1;
            }));
            ahpRoot.then(Commands.literal("guidebook_config").executes(context -> {
                net.dawson.adorablehamsterpets.networking.NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(),
                        net.dawson.adorablehamsterpets.networking.payload.OpenGuidebookConfigPayload.INSTANCE);
                return 1;
            }));
        }

        // --- 1. Utilities ---
        // OP Required
        ahpRoot.then(Commands.literal("print_genetics_report")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> PlayerCommandUtil.executeGeneticsReport(context.getSource(), "log"))
                .then(Commands.argument("output", StringArgument.word()).suggests(REPORT_OUTPUT_SUGGESTIONS)
                        .executes(context -> PlayerCommandUtil.executeGeneticsReport(context.getSource(), StringArgument.getString(context, "output")))
                )
        );

        ahpRoot.then(Commands.literal("set_age")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.argument("amount", DoubleArgument.doubleArg(0))
                        .then(Commands.argument("unit", StringArgument.word()).suggests(TIME_UNIT_SUGGESTIONS)
                                .executes(context -> PlayerCommandUtil.executeSetAge(context.getSource(), DoubleArgument.getDouble(context, "amount"), StringArgument.getString(context, "unit"), Collections.emptyList()))
                                .then(Commands.argument("targets", EntityArgument.entities())
                                        .executes(context -> PlayerCommandUtil.executeSetAge(context.getSource(), DoubleArgument.getDouble(context, "amount"), StringArgument.getString(context, "unit"), EntityArgument.getEntities(context, "targets")))
                                )
                        )
                )
        );

        ahpRoot.then(Commands.literal("reset_player_breeding_history")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> PlayerCommandUtil.executeResetPlayerBreedingHistory(context.getSource(), Collections.singletonList(context.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(context -> PlayerCommandUtil.executeResetPlayerBreedingHistory(context.getSource(), EntityArgument.getPlayers(context, "players")))
                )
        );

        ahpRoot.then(Commands.literal("reset_hamster_breeding_history")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> PlayerCommandUtil.executeResetHamsterBreedingHistory(context.getSource(), Collections.emptyList()))
                .then(Commands.argument("hamsters", EntityArgument.entities())
                        .executes(context -> PlayerCommandUtil.executeResetHamsterBreedingHistory(context.getSource(), EntityArgument.getEntities(context, "hamsters")))
                )
        );

        ahpRoot.then(Commands.literal("redstone_fever")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("apply")
                        .executes(context -> RedstoneFeverCommandUtil.apply(
                                context.getSource(), Collections.emptyList()))
                        .then(Commands.argument("hamsters", EntityArgument.entities())
                                .executes(context -> RedstoneFeverCommandUtil.apply(
                                        context.getSource(), EntityArgument.getEntities(context, "hamsters")))))
                .then(Commands.literal("cure")
                        .executes(context -> RedstoneFeverCommandUtil.cure(
                                context.getSource(), Collections.emptyList()))
                        .then(Commands.argument("hamsters", EntityArgument.entities())
                                .executes(context -> RedstoneFeverCommandUtil.cure(
                                        context.getSource(), EntityArgument.getEntities(context, "hamsters")))))
        );

        ahpRoot.then(Commands.literal("reset_hamster")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> HamsterResetCommandUtil.reset(context.getSource(), Collections.emptyList()))
                .then(Commands.argument("hamsters", EntityArgument.entities())
                        .executes(context -> HamsterResetCommandUtil.reset(
                                context.getSource(), EntityArgument.getEntities(context, "hamsters"))))
        );

        ahpRoot.then(Commands.literal("unlock_all_advancements")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> PlayerCommandUtil.executeUnlockAllModAdvancements(context.getSource()))
        );

        ahpRoot.then(Commands.literal("reset_tree_economy")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> PlayerCommandUtil.executeResetHeistHistory(context.getSource()))
        );

        // No OP required
        ahpRoot.then(Commands.literal("trigger_guidebook_fx")
                .executes(context -> PlayerCommandUtil.executeTriggerBookEffects(context.getSource()))
        );

        // --- 2. Genetics & Spawning Engine ---
        // OP Required
        ahpRoot.then(Commands.literal("undo_last_spawn")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(context -> HamsterSpawnCommandUtil.executeUndoLastSpawn(context.getSource()))
        );

        ahpRoot.then(Commands.literal("spawn_all_bases_2D")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.argument("with_wild_overlays", BooleanArgument.bool())
                        .then(Commands.argument("with_sample_breeding_overlays", BooleanArgument.bool())
                                .then(Commands.argument("author", StringArgument.word()).suggests(AUTHOR_SUGGESTIONS)
                                        .then(Commands.argument("spacing_multiplier", DoubleArgument.doubleArg(0.1))
                                                .then(Commands.argument("randomize_sitting", BooleanArgument.bool())
                                                        .then(Commands.argument("randomize_sleeping", BooleanArgument.bool())
                                                                .then(Commands.argument("match_player_yaw", BooleanArgument.bool())
                                                                        .then(Commands.argument("randomize_yaw", BooleanArgument.bool())
                                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), BooleanArgument.getBool(context, "randomize_yaw")))
                                                                        )
                                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), false))
                                                                )
                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), false, false))
                                                        )
                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), true, false, false))
                                                )
                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), true, true, false, false))
                                        )
                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), 1.0, true, true, false, false))
                                )
                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), "all", 1.0, true, true, false, false))
                        )
                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), false, "all", 1.0, true, true, false, false))
                )
                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases2D(context.getSource(), false, false, "all", 1.0, true, true, false, false))
        );

        ahpRoot.then(Commands.literal("spawn_all_bases_3D")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.argument("with_wild_overlays", BooleanArgument.bool())
                        .then(Commands.argument("with_sample_breeding_overlays", BooleanArgument.bool())
                                .then(Commands.argument("author", StringArgument.word()).suggests(AUTHOR_SUGGESTIONS)
                                        .then(Commands.argument("spacing_multiplier", DoubleArgument.doubleArg(0.1))
                                                .then(Commands.argument("randomize_sitting", BooleanArgument.bool())
                                                        .then(Commands.argument("randomize_sleeping", BooleanArgument.bool())
                                                                .then(Commands.argument("match_player_yaw", BooleanArgument.bool())
                                                                        .then(Commands.argument("randomize_yaw", BooleanArgument.bool())
                                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), BooleanArgument.getBool(context, "randomize_yaw")))
                                                                        )
                                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), false))
                                                                )
                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), false, false))
                                                        )
                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), true, false, false))
                                                )
                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), DoubleArgument.getDouble(context, "spacing_multiplier"), true, true, false, false))
                                        )
                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), StringArgument.getString(context, "author"), 1.0, true, true, false, false))
                                )
                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), BooleanArgument.getBool(context, "with_sample_breeding_overlays"), "all", 1.0, true, true, false, false))
                        )
                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), BooleanArgument.getBool(context, "with_wild_overlays"), false, "all", 1.0, true, true, false, false))
                )
                .executes(context -> HamsterSpawnCommandUtil.executeSpawnAllBases3D(context.getSource(), false, false, "all", 1.0, true, true, false, false))
        );

        ahpRoot.then(Commands.literal("spawn_random_group")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.argument("count", StringArgument.word()).suggests(COUNT_SUGGESTIONS)
                        .then(Commands.argument("ignore_safety_limits", BooleanArgument.bool())
                                .then(Commands.argument("spacing_multiplier", DoubleArgument.doubleArg(0.1))
                                        .then(Commands.argument("randomize_sitting", BooleanArgument.bool())
                                                .then(Commands.argument("randomize_sleeping", BooleanArgument.bool())
                                                        .then(Commands.argument("match_player_yaw", BooleanArgument.bool())
                                                                .then(Commands.argument("randomize_yaw", BooleanArgument.bool())
                                                                        .then(Commands.argument("use_wild_overlay_rules_for_breeding_overlays", BooleanArgument.bool())
                                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), BooleanArgument.getBool(context, "randomize_yaw"), BooleanArgument.getBool(context, "use_wild_overlay_rules_for_breeding_overlays")))
                                                                        )
                                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), BooleanArgument.getBool(context, "randomize_yaw"), false))
                                                                )
                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), BooleanArgument.getBool(context, "match_player_yaw"), false, false))
                                                        )
                                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), BooleanArgument.getBool(context, "randomize_sleeping"), false, false, false))
                                                )
                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), BooleanArgument.getBool(context, "randomize_sitting"), true, false, false, false))
                                        )
                                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), DoubleArgument.getDouble(context, "spacing_multiplier"), true, true, false, false, false))
                                )
                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), BooleanArgument.getBool(context, "ignore_safety_limits"), 1.0, true, true, false, false, false))
                        )
                        .executes(context -> HamsterSpawnCommandUtil.executeSpawnRandomGroup(context.getSource(), StringArgument.getString(context, "count"), false, 1.0, true, true, false, false, false))
                )
        );

        ahpRoot.then(Commands.literal("spawn")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("hamster")
                        .then(Commands.argument("basePalette", StringArgument.word()).suggests(PALETTE_SUGGESTIONS)
                                .then(Commands.argument("wildPattern", StringArgument.word()).suggests(PATTERN_SUGGESTIONS)
                                        .then(Commands.argument("wildPalette", StringArgument.word()).suggests(PALETTE_SUGGESTIONS)
                                                .then(Commands.argument("breedPattern", StringArgument.word()).suggests(PATTERN_SUGGESTIONS)
                                                        .then(Commands.argument("breedPalette", StringArgument.word()).suggests(PALETTE_SUGGESTIONS)
                                                                .then(Commands.argument("eyes", StringArgument.word()).suggests(EYE_SUGGESTIONS)
                                                                        .then(Commands.argument("pose", StringArgument.word()).suggests(POSE_SUGGESTIONS)
                                                                                .executes(context -> HamsterSpawnCommandUtil.executeSpawnSpecific(
                                                                                        context.getSource(),
                                                                                        StringArgument.getString(context, "basePalette"),
                                                                                        StringArgument.getString(context, "wildPattern"),
                                                                                        StringArgument.getString(context, "wildPalette"),
                                                                                        StringArgument.getString(context, "breedPattern"),
                                                                                        StringArgument.getString(context, "breedPalette"),
                                                                                        StringArgument.getString(context, "eyes"),
                                                                                        StringArgument.getString(context, "pose")
                                                                                ))
                                                                        )
                                                                ))))))));
        // Register root node to the dispatcher
        dispatcher.register(ahpRoot);
    }
}
