package nextech.gui;

import java.util.function.DoubleSupplier;

/**
 * Decides, once per intended attack, whether to hit, fake a miss, or stay silent while a
 * miss pause is running. Pure: time and randomness are injected.
 */
public final class MissPolicy {

    public enum Verdict { ATTACK, MISS_SWING, SUPPRESS }

    private final DoubleSupplier random01;
    private long lockedUntilMs = Long.MIN_VALUE;
    private int consecutiveMisses;

    /** @param random01 must return values in [0, 1). */
    public MissPolicy(DoubleSupplier random01) {
        this.random01 = random01;
    }

    public Verdict decide(TriggerSettings s, long nowMs) {
        if (nowMs < lockedUntilMs) {
            return Verdict.SUPPRESS;
        }
        boolean mayMiss = s.missChancePercent() > 0 && consecutiveMisses < s.maxConsecutiveMisses();
        if (mayMiss && random01.getAsDouble() * 100.0 < s.missChancePercent()) {
            consecutiveMisses++;
            long span = (long) s.missPauseMaxMs() - s.missPauseMinMs();
            lockedUntilMs = nowMs + s.missPauseMinMs() + (long) (random01.getAsDouble() * (span + 1));
            return Verdict.MISS_SWING;
        }
        consecutiveMisses = 0;
        return Verdict.ATTACK;
    }

    public void reset() {
        lockedUntilMs = Long.MIN_VALUE;
        consecutiveMisses = 0;
    }
}
