package com.snow.snowing.client.util.impl.animation;

import com.snow.snowing.client.util.impl.animation.util.Easings;

public class AnimationUtil {
    private float value;
    private float toValue;
    private boolean alive;
    private long startTime;
    private float duration;
    private Easings.Easing easing;

    public void set(double value) {
        this.value = (float) value;
        this.toValue = (float) value;
        this.alive = false;
    }

    public void run(double toValue, double duration, Easings.Easing easing) {
        this.toValue = (float) toValue;
        this.duration = (float) duration;
        this.easing = easing;
        this.startTime = System.currentTimeMillis();
        this.alive = true;
    }

    public void update() {
        if (!alive) return;
        long elapsed = System.currentTimeMillis() - startTime;
        float t = Math.min(1f, elapsed / duration);
        float eased = easing.apply(t);
        value = value + (toValue - value) * eased;
        if (t >= 1f) {
            value = toValue;
            alive = false;
        }
    }

    public float get() {
        return value;
    }

    public boolean isAlive() {
        return alive;
    }

    public double getToValue() {
        return toValue;
    }
}
