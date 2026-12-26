package org.wet.world_event_tracker.utils.type;

/**
 * Small immutable pair replacement for the removed {@code net.minecraft.util.Pair}.
 */
public record Pair<L, R>(L left, R right) {
    public L getLeft() {
        return left;
    }

    public R getRight() {
        return right;
    }
}
