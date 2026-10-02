package net.dawson.adorablehamsterpets.flute;

import java.util.UUID;

public final class FlutePoliciesTest {
    private static void check(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        for (int target : new int[]{-1, 0, 1, 4, 100}) {
            int previous = 60;
            for (int progress = -2; progress <= 105; progress++) {
                int delay = FluteTrainingPolicy.responseDelayTicks(progress, target);
                check(delay >= 20 && delay <= previous, "Training must improve monotonically within bounds");
                previous = delay;
            }
            check(previous == 20, "Mastery delay");
        }
        check(FluteTrainingPolicy.tier(0, 100) == FluteTrainingPolicy.Tier.UNTRAINED, "Untrained");
        check(FluteTrainingPolicy.tier(25, 100) == FluteTrainingPolicy.Tier.LEARNING, "Quarter mastery");
        check(FluteTrainingPolicy.tier(50, 100) == FluteTrainingPolicy.Tier.RESPONSIVE, "Half mastery");
        check(FluteTrainingPolicy.tier(100, 100) == FluteTrainingPolicy.Tier.ATTUNED, "Mastery");
        for (int bits = 0; bits < 16; bits++) {
            boolean active = (bits & 1) != 0, valid = (bits & 2) != 0;
            boolean normal = (bits & 4) != 0, cooldown = (bits & 8) != 0;
            boolean admitted = FlutePerformancePolicy.canUse(active, valid, normal, cooldown);
            if (!valid || cooldown || (active && !normal)) check(!admitted, "Invalid performance admitted");
            else check(admitted, "Valid performance refused");
            check(FlutePerformancePolicy.remainsBound(active, valid, normal, cooldown) == (bits == 15), "Binding must require every condition");
        }
        check(FlutePerformancePolicy.repeatAction(49, 100, 50) == FlutePerformancePolicy.RepeatAction.REPLACE, "Before layering threshold");
        check(FlutePerformancePolicy.repeatAction(50, 100, 50) == FlutePerformancePolicy.RepeatAction.LAYER, "At layering threshold");
        check(FlutePerformancePolicy.selectMode(true, true, true) == FlutePerformancePolicy.Mode.NORMAL, "Reserved target");
        check(FlutePerformancePolicy.selectMode(true, true, false) == FlutePerformancePolicy.Mode.SHOULDER_CALL, "Available target");
        UUID owner = UUID.randomUUID(), other = UUID.randomUUID();
        check(AcornMusicDiscRewardPolicy.evaluate(true, true, true, owner, owner, true) == AcornMusicDiscRewardPolicy.Outcome.ACORN_DISC, "Qualified reward");
        check(AcornMusicDiscRewardPolicy.evaluate(true, true, true, owner, owner, false) == AcornMusicDiscRewardPolicy.Outcome.CHEESE_DISC, "Consumed reward cannot repeat");
        check(AcornMusicDiscRewardPolicy.evaluate(true, true, true, other, owner, true) == AcornMusicDiscRewardPolicy.Outcome.CHEESE_DISC, "Another player cannot claim reward");
        check(AcornMusicDiscRewardPolicy.evaluate(true, true, true, null, owner, true) == AcornMusicDiscRewardPolicy.Outcome.CHEESE_DISC, "Missing thrower");
        check(AcornMusicDiscRewardPolicy.evaluate(false, true, true, owner, owner, true) == AcornMusicDiscRewardPolicy.Outcome.NONE, "Living creeper");
        check(AcornMusicDiscRewardPolicy.evaluate(true, false, true, owner, owner, true) == AcornMusicDiscRewardPolicy.Outcome.NONE, "Uncharged creeper");
        System.out.println("Flute policy boundary checks passed");
    }
}
