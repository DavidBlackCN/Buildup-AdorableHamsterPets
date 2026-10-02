package net.dawson.adorablehamsterpets.effect;

import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public final class ModStatusEffects {
    public static final Holder<MobEffect> FEATHER_YEETING = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, "feather_yeeting"),
            new FeatherYeetingStatusEffect());

    private ModStatusEffects() {}

    public static void register() {
        // Loading this class registers the effect during common initialization.
    }
}
