package net.dawson.adorablehamsterpets.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class AcornMusicDiscCriterion extends SimpleCriterionTrigger<AcornMusicDiscCriterion.Conditions> {

    private static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Conditions::player)
    ).apply(instance, Conditions::new));

    public void trigger(ServerPlayer player) {
        this.trigger(player, conditions -> conditions.matches(player));
    }

    @Override
    public Codec<Conditions> codec() {
        return CODEC;
    }

    public record Conditions(Optional<Holder<LootItemCondition>> player) implements SimpleCriterionTrigger.SimpleInstance {
        private boolean matches(ServerPlayer playerEntity) {
            return this.player.isEmpty()
                    || this.player.get().value().test(EntityPredicate.createContext(playerEntity, playerEntity));
        }
    }
}
