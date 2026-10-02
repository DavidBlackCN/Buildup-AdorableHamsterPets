package net.dawson.adorablehamsterpets.config;

import me.fzzyhmstrs.fzzy_config.annotations.NonSync;
import me.fzzyhmstrs.fzzy_config.annotations.Translation;
import me.fzzyhmstrs.fzzy_config.api.SaveType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigAction;
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup;
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds;
import me.fzzyhmstrs.fzzy_config.util.Translatable;
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedAny;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Translatable.Name("Visuals & UI")
@Translatable.Desc("Client-side aesthetics, performance toggles, and HUD elements.")
public class AhpUiConfig extends Config {

    public AhpUiConfig() {
        super(Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, "ui"));

    }

    @Override
    @NotNull
    public SaveType saveType() {
        return SaveType.SEPARATE;
    }

    // --- UI & Quality of Life ---
    @Translatable.Name("UI & Quality of Life")
    @Translatable.Desc("Here's where you can tweak the knobs and dials for anything that pops up on your screen.")
    public ConfigGroup uiPreferences = new ConfigGroup("uiPreferences", true);

    @Translatable.Name("Jade Overlay Settings")
    @Translatable.Desc("Fine-tune the voyeuristic amount of genetic data you see when staring at a hamster. Also includes toggles for Jade's default info. Note that these toggles do not affect any entities except hamsters.")
    public ConfigGroup jadeOverlaySettings = new ConfigGroup("jadeOverlaySettings", true);

    @NonSync
    @Translatable.Name("Require Sneak for Custom Info")
    @Translatable.Desc("If true, you must hold sneak to expose their genetic secrets. If false, their DNA is proudly broadcasted to you at all times. Set to False by default so I don't get spammed on Discord.")
    public boolean requireSneakForCustomJadeInfo = false;

    @NonSync
    @Translatable.Name("Require Sneak for Default Info")
    @Translatable.Desc("If true, the default Jade info will also be hidden unless you are actively sneaking. This setting only matters if 'Require Sneaking' is enabled above.")
    public boolean requireSneakForDefaultJadeInfo = false;

    @NonSync
    @Translatable.Name("Show Entity Name")
    @Translatable.Desc("Display the default Jade entity name. You know, 'Hampter'.")
    public boolean showJadeEntityName = true;

    @NonSync
    @Translatable.Name("Show Health")
    @Translatable.Desc("Display the default Jade health hearts. In case you want to know exactly how close your hamster is to the great beyond.")
    public boolean showJadeEntityHealth = true;

    @NonSync
    @Translatable.Name("Show Growth Time")
    @Translatable.Desc("Display the default Jade growth timer that shows how long until babies become adults. Useful if you believe age is just a feeling.")
    public boolean showJadeGrowthTime = true;

    @NonSync
    @Translatable.Name("Show Owner")
    @Translatable.Desc("Display the default Jade owner name. So everyone knows who is responsible when it happens.")
    public boolean showJadeOwner = true;

    @NonSync
    @Translatable.Name("Show Age")
    @Translatable.Desc("Display how long this hamster has managed to survive your world.")
    public boolean showJadeAge = true;

    @NonSync
    @Translatable.Name("Show Base Coat")
    @Translatable.Desc("Display the underlying fur palette.")
    public boolean showJadeBaseCoat = true;

    @NonSync
    @Translatable.Name("Show Wild Overlay")
    @Translatable.Desc("Display the naturally occurring fur overlay patterns.")
    public boolean showJadeWildOverlay = true;

    @NonSync
    @Translatable.Name("Show Breeding Overlay")
    @Translatable.Desc("Display the mutations you caused by genetic engineering.")
    public boolean showJadeBreedingOverlay = true;

    @NonSync
    @Translatable.Name("Show Eye Color")
    @Translatable.Desc("Display whether they possess the recessive red eye gene. Helpful since the eyes still appear black.")
    public boolean showJadeEyeColor = true;

    @NonSync
    @Translatable.Name("Show Aggression State")
    @Translatable.Desc("Display whether the hamster is currently in Pacifist, Menace, or just Standard aggression mode.")
    public boolean showJadeAggressionState = true;

    @NonSync
    @Translatable.Name("Show Redstone Fever Recovery")
    @Translatable.Desc("Show Severe, Recovering, or Nearly Cured while looking at a fevered hamster.")
    public boolean showJadeRedstoneFeverRecovery = false;

    @NonSync
    @Translatable.Name("Show Flute Training")
    @Translatable.Desc("Show whether a hamster is Untrained, Learning, Responsive, or Attuned to the Acorn Flute. The more in sync, the faster the hamster will respond when you use the flute to call it to your shoulder.")
    public boolean showJadeFluteTraining = false;

    @NonSync
    @ConfigGroup.Pop
    @Translatable.Name("Show Inventory")
    @Translatable.Desc("Display the default Jade inventory contents so you can see what your hamster is hoarding.")
    public boolean showJadeInventory = true;

    @Translatable.Name("Action Bar Messages")
    @Translatable.Desc("Toggle and change the duration of the various little status mumbles that appear above your hotbar.")
    public ConfigGroup actionBarMessages = new ConfigGroup("actionBarMessages", true);

    @NonSync
    @Translatable.Name("Action Bar Duration")
    @Translatable.Desc("The duration (in ticks) that action bar messages stay on screen. Only affects your personal computer. Vanilla is 60 (3 seconds), which is barely enough time to realize you're reading. Crank this up to savor the text. (20 ticks = 1 second).")
    public ValidatedInt actionBarDuration = new ValidatedInt(100, 300, 40);

    @NonSync
    @Translatable.Name("Throw Cancellation Warning")
    @Translatable.Desc("Whether to display the chat warning when you cancel a hamster throw by releasing the button too early.")
    public boolean enableThrowCancellationWarning = true;

    @NonSync
    @Translatable.Name("Shoulder Dismount Messages")
    @Translatable.Desc("Little status mumbles when your co-pilot disembarks.")
    public boolean enableShoulderDismountMessages = true;

    @NonSync
    @Translatable.Name("Tree Heist Start Message")
    @Translatable.Desc("Whether to show an action bar message when a Tree Heist begins.")
    public boolean enableTreeHeistStartMessage = true;

    @NonSync
    @Translatable.Name("Bed Break Notification")
    @Translatable.Desc("Get an action bar message when your hamster's bed is broken. Here's where you can turn it off if you prefer... complete immersion.")
    public boolean enableBedBreakMessage = true;

    @NonSync
    @ConfigGroup.Pop
    @Translatable.Name("Tamed Baby Warning")
    @Translatable.Desc("Warns you when a newly tamed baby hamster refuses to follow you and informs you how to unlink them from their parent.")
    public boolean enableTamedBabyWarningMessage = true;

    @Translatable.Name("Hamster Renaming")
    @Translatable.Desc("Because 'Hamster #42' lacks a certain personal touch, here are some settings to control how hamsters get renamed.")
    public ConfigGroup naming = new ConfigGroup("naming", true);

    @Translatable.Name("Consume Name Tag")
    @Translatable.Desc("If true, you must have a Name Tag in your inventory (or the hamster's cheeks) to confirm the rename, and it will be consumed. True by default to keep things vanilla-friendly-ish.")
    public boolean consumeNameTagForGuiRename = true;

    @NonSync
    @ConfigGroup.Pop
    @Translatable.Name("Pencil Icon Placement")
    @Translatable.Desc("Which side of the name the little pencil icon sits on. For the easterners who prefer reading from right to left.")
    public ValidatedEnum<RenameIconPlacement> renameIconPlacement = new ValidatedEnum<>(RenameIconPlacement.LEFT);

    @NonSync
    @Translatable.Name("Mod Item Tooltips")
    @Translatable.Desc("Helpful whispers on what the heck that cucumber is for.")
    public boolean enableItemTooltips = true;

    @NonSync
    @Translatable.Name("Age Progression IRL Time")
    @Translatable.Desc("If true, the hamster's age progresses at real-world speed (24 hours = 1 day) instead of Minecraft speed (20 minutes = 1 day).")
    public boolean displayAgeInIrlTime = false;

    @NonSync
    @ConfigGroup.Pop
    @Translatable.Name("Jade Hamster Debug Info")
    @Translatable.Desc("More stats than anyone asked for. Defaults to off— mercifully.")
    public boolean enableJadeHamsterDebugInfo = false;

    // --- Falling Leaf Settings ---
    @Translatable.Name("Falling Leaf Settings")
    @Translatable.Desc("Here's where you tweak the behavior of the floaty leaf particles spawned from Hamster Bedding. Didn't know you could spawn particles from Hamster Bedding? Try to keep up.")
    public ConfigGroup particleEffects = new ConfigGroup("particleEffects", true);

    @NonSync
    @Translatable.Name("Gust Volume")
    @Translatable.Desc("How loud the wind gust sound effect is, for you overachievers who are running 15 different sound physics mods. 1.0 is default, 0.0 is silent.")
    public ValidatedFloat leafGustVolume = new ValidatedFloat(0.3f, 3.0f, 0.0f);

    @NonSync
    @Translatable.Name("Dynamic Drift")
    @Translatable.Desc("Should the gentle, drift of Hamster Bedding leaf particles slowly change direction over time? If true, it's a slow, majestic rotation. (It takes a bout 3 minutes to make a full 360 degree rotation). If false, you get to pick a static wind direction below.")
    public ValidatedBoolean enableDynamicDriftAngle = new ValidatedBoolean(true);

    // Helper field to gate the static angle slider. This is true when the dynamic toggle is OFF.
    private final ValidatedField<Boolean> isDynamicDriftDisabled =
            enableDynamicDriftAngle.map(value -> !value, value -> !value);

    @NonSync
    @ConfigGroup.Pop
    @Translatable.Name("Static Drift Angle")
    @Translatable.Desc("Set a fixed direction for the universal leaf drift (0-360 degrees). 0 = South, 90 = West, 180 = North, 270 = East. Or just slide it until it looks cool. Whatever. Only works if 'Dynamic Drift' is off.")
    public ValidatedCondition<Integer> staticDriftAngle =
            new ValidatedInt(0, 360, 0)
                    .toCondition(
                            isDynamicDriftDisabled,
                            Component.translatable("config.adorablehamsterpets.condition.dynamic_drift_off"),
                            () -> 0
                    );
}
