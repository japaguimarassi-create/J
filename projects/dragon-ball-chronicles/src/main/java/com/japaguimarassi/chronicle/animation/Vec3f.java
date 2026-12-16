package com.japaguimarassi.chronicle.animation;

public record Vec3f(float x, float y, float z) {
    public static final Vec3f ZERO = new Vec3f(0, 0, 0);
    public static final Vec3f ONE = new Vec3f(1, 1, 1);

    public static Vec3f lerp(Vec3f from, Vec3f to, float alpha) {
        return new Vec3f(
                from.x + (to.x - from.x) * alpha,
                from.y + (to.y - from.y) * alpha,
                from.z + (to.z - from.z) * alpha
        );
    }
}