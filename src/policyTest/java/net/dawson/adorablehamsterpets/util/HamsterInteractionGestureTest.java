package net.dawson.adorablehamsterpets.util;

import static net.dawson.adorablehamsterpets.util.HamsterInteractionGestureUtil.*;

public final class HamsterInteractionGestureTest {
    public static void main(String[] args) {
        // A flower shared by the accessory and pacifist-item lists has one action per gesture.
        require(isAggressionToggleGesture(false, true, false, false), "flower click calms combat");
        require(!isAccessoryEquipGesture(false, true), "flower click does not equip");
        require(!isAggressionToggleGesture(true, true, false, false), "sneaking preserves aggression");
        require(isAccessoryEquipGesture(true, true), "sneaking equips the flower");
        require(isAccessoryEquipGesture(false, false), "ordinary accessories retain normal click");
        require(!isAccessoryEquipGesture(true, false), "sneaking does not equip other accessories");
        require(!isAggressionToggleGesture(false, false, false, false), "unrelated items fall through");
        require(isAggressionToggleGesture(false, false, true, true), "overlapping aggression items accepted");
        require(resolvePacifistItemAction(false, true) == PacifistItemAction.END_FIGHT_IN_STANDARD,
                "active menace combat calms to standard");
        require(resolvePacifistItemAction(false, false) == PacifistItemAction.ENABLE_PACIFIST,
                "idle hamster switches to pacifist");
        require(resolvePacifistItemAction(true, true) == PacifistItemAction.FALL_THROUGH,
                "already pacifist does not consume another item");
        System.out.println("Interaction gestures: 11 checks passed");
    }

    private static void require(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
