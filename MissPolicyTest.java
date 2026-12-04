package nextech.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MissPolicyTest {

    private static MissPolicy policy(double... values) {
        int[] i = {0};
        return new MissPolicy(() -> values[Math.min(i[0]++, values.length - 1)]);
    }

    @Test
    void zeroChanceAlwaysAttacksAndConsumesNoRandom() {
        MissPolicy p = policy(0.0);
        TriggerSettings s = new TriggerSettings(0, 100, 300, 2);
        for (int t = 0; t < 5; t++) {
            assertEquals(MissPolicy.Verdict.ATTACK, p.decide(s, 1000 + t));
        }
    }

    @Test
    void missThenSuppressedThenAttackAfterPause() {
        MissPolicy p = policy(0.0, 0.0, 0.9);
        TriggerSettings s = new TriggerSettings(50, 100, 300, 2);
        assertEquals(MissPolicy.Verdict.MISS_SWING, p.decide(s, 1000));
        assertEquals(MissPolicy.Verdict.SUPPRESS, p.decide(s, 1099));
        assertEquals(MissPolicy.Verdict.ATTACK, p.decide(s, 1100));
    }

    @Test
    void consecutiveMissCapForcesAttack() {
        MissPolicy p = policy(0.0);
        TriggerSettings s = new TriggerSettings(50, 100, 100, 1);
        assertEquals(MissPolicy.Verdict.MISS_SWING, p.decide(s, 1000));
        assertEquals(MissPolicy.Verdict.ATTACK, p.decide(s, 1100));
        assertEquals(MissPolicy.Verdict.MISS_SWING, p.decide(s, 1200));
    }

    @Test
    void settingsAreClamped() {
        TriggerSettings s = new TriggerSettings(999, 500, 10, 99);
        assertEquals(TriggerSettings.MISS_CHANCE_MAX_PERCENT, s.missChancePercent());
        assertEquals(500, s.missPauseMaxMs());
        assertEquals(TriggerSettings.CONSECUTIVE_MAX_LIMIT, s.maxConsecutiveMisses());
    }
}
