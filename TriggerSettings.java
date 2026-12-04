package nextech.gui;

import java.util.Properties;

/** Immutable, always-valid settings. Pure: no Minecraft types. */
public record TriggerSettings(int missChancePercent, int missPauseMinMs, int missPauseMaxMs, int maxConsecutiveMisses) {

    /** Design cap so the trigger never degrades into a mostly-missing bot. */
    public static final int MISS_CHANCE_MAX_PERCENT = 50;
    public static final int PAUSE_MAX_LIMIT_MS = 2000;
    public static final int CONSECUTIVE_MAX_LIMIT = 5;

    // UNCALIBRATED starting values, chosen by me, not measured against any server.
    private static final int DEFAULT_MISS_CHANCE = 10;
    private static final int DEFAULT_PAUSE_MIN = 120;
    private static final int DEFAULT_PAUSE_MAX = 350;
    private static final int DEFAULT_CONSECUTIVE = 2;

    public TriggerSettings {
        missChancePercent = clamp(missChancePercent, 0, MISS_CHANCE_MAX_PERCENT);
        missPauseMinMs = clamp(missPauseMinMs, 0, PAUSE_MAX_LIMIT_MS);
        missPauseMaxMs = clamp(missPauseMaxMs, missPauseMinMs, PAUSE_MAX_LIMIT_MS);
        maxConsecutiveMisses = clamp(maxConsecutiveMisses, 1, CONSECUTIVE_MAX_LIMIT);
    }

    public static TriggerSettings defaults() {
        return new TriggerSettings(DEFAULT_MISS_CHANCE, DEFAULT_PAUSE_MIN, DEFAULT_PAUSE_MAX, DEFAULT_CONSECUTIVE);
    }

    public TriggerSettings withMissChancePercent(int value) {
        return new TriggerSettings(value, missPauseMinMs, missPauseMaxMs, maxConsecutiveMisses);
    }

    public static TriggerSettings fromProperties(Properties p) {
        TriggerSettings d = defaults();
        return new TriggerSettings(
                parseInt(p, "missChancePercent", d.missChancePercent),
                parseInt(p, "missPauseMinMs", d.missPauseMinMs),
                parseInt(p, "missPauseMaxMs", d.missPauseMaxMs),
                parseInt(p, "maxConsecutiveMisses", d.maxConsecutiveMisses));
    }

    public Properties toProperties() {
        Properties p = new Properties();
        p.setProperty("missChancePercent", Integer.toString(missChancePercent));
        p.setProperty("missPauseMinMs", Integer.toString(missPauseMinMs));
        p.setProperty("missPauseMaxMs", Integer.toString(missPauseMaxMs));
        p.setProperty("maxConsecutiveMisses", Integer.toString(maxConsecutiveMisses));
        return p;
    }

    private static int parseInt(Properties p, String key, int fallback) {
        String raw = p.getProperty(key);
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
