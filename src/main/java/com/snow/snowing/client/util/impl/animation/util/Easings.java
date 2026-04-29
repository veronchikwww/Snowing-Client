package com.snow.snowing.client.util.impl.animation.util;

public class Easings {
    public interface Easing {
        float apply(float t);
    }

    public static final Easing CUBIC_OUT = t -> 1 - (1 - t) * (1 - t) * (1 - t);
    public static final Easing CUBIC_IN = t -> t * t * t;
}
