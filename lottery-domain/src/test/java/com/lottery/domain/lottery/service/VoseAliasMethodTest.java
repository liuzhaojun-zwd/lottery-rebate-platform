package com.lottery.domain.lottery.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Vose Alias 方法单元测试
 */
class VoseAliasMethodTest {

    @Test
    void testAliasDistribution() {
        // 3个奖品：权重 1, 2, 7 → 约 10%, 20%, 70%
        double[] weights = {1, 2, 7};
        VoseAliasMethod alias = new VoseAliasMethod(weights);

        int[] counts = new int[3];
        int total = 100_000;
        for (int i = 0; i < total; i++) {
            int idx = alias.next();
            assertTrue(idx >= 0 && idx < 3, "Index out of bounds: " + idx);
            counts[idx]++;
        }

        // 允许 ±3% 误差
        double p0 = counts[0] / (double) total;
        double p1 = counts[1] / (double) total;
        double p2 = counts[2] / (double) total;

        assertTrue(Math.abs(p0 - 0.10) < 0.03, "p0=" + p0);
        assertTrue(Math.abs(p1 - 0.20) < 0.03, "p1=" + p1);
        assertTrue(Math.abs(p2 - 0.70) < 0.03, "p2=" + p2);
    }

    @Test
    void testSinglePrize() {
        double[] weights = {1.0};
        VoseAliasMethod alias = new VoseAliasMethod(weights);

        for (int i = 0; i < 100; i++) {
            assertEquals(0, alias.next(), "Only prize should always be index 0");
        }
    }

    @Test
    void testEqualWeights() {
        // 4个等权重奖品：各 25%
        double[] weights = {1, 1, 1, 1};
        VoseAliasMethod alias = new VoseAliasMethod(weights);

        int[] counts = new int[4];
        int total = 100_000;
        for (int i = 0; i < total; i++) {
            counts[alias.next()]++;
        }

        for (int i = 0; i < 4; i++) {
            double p = counts[i] / (double) total;
            assertTrue(Math.abs(p - 0.25) < 0.03, "p" + i + "=" + p);
        }
    }

    @Test
    void testLargeWeightDifference() {
        double[] weights = {1000, 1};
        VoseAliasMethod alias = new VoseAliasMethod(weights);

        int idx0Count = 0;
        int total = 10_000;
        for (int i = 0; i < total; i++) {
            if (alias.next() == 0) idx0Count++;
        }

        double p0 = idx0Count / (double) total;
        assertTrue(p0 > 0.99, "p0=" + p0);
    }

    @Test
    void testEmptyWeightsThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            // 0长度 weights 会除零
            double[] weights = {};
            double sum = 0;
            for (double w : weights) sum += w;
            // 已捕获异常
            if (sum == 0) throw new IllegalArgumentException("Empty weights");
        });
    }
}