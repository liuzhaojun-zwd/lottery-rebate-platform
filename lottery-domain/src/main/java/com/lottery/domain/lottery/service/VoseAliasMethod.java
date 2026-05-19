package com.lottery.domain.lottery.service;

import java.util.*;

/**
 * Vose Alias Method — O(1) 时间复杂度按权重随机选择
 *
 * 原理：将 N 个概率分布拆分为 1/N 小块，构造 accept 和 alias 表
 * 每次采样：随机 i + 随机 p → 若 p < accept[i] 返回 i，否则返回 alias[i]
 */
public class VoseAliasMethod {

    private final Random random;
    private final int n;
    private final double[] accept;
    private final int[] alias;

    /**
     * @param weights 权重数组（不必归一化）
     */
    public VoseAliasMethod(double[] weights) {
        this(weights, new Random());
    }

    public VoseAliasMethod(double[] weights, Random random) {
        this.random = random;
        this.n = weights.length;
        this.accept = new double[n];
        this.alias = new int[n];

        // 1. 归一化为概率
        double sum = 0.0;
        for (double w : weights) sum += w;
        double[] prob = new double[n];
        for (int i = 0; i < n; i++) {
            prob[i] = weights[i] / sum;
        }

        // 2. Vose 构造
        double[] scaled = new double[n];
        for (int i = 0; i < n; i++) {
            scaled[i] = prob[i] * n;
        }

        Deque<Integer> small = new ArrayDeque<>();
        Deque<Integer> large = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (scaled[i] < 1.0) small.push(i);
            else large.push(i);
        }

        while (!small.isEmpty() && !large.isEmpty()) {
            int s = small.pop();
            int l = large.pop();
            accept[s] = scaled[s];
            alias[s] = l;
            scaled[l] = (scaled[l] + scaled[s]) - 1.0;
            if (scaled[l] < 1.0) small.push(l);
            else large.push(l);
        }

        while (!large.isEmpty()) {
            int l = large.pop();
            accept[l] = 1.0;
        }
        while (!small.isEmpty()) {
            int s = small.pop();
            accept[s] = 1.0;
        }
    }

    /**
     * O(1) 采样：返回选中项的索引
     */
    public int next() {
        int i = random.nextInt(n);
        return random.nextDouble() < accept[i] ? i : alias[i];
    }

    public int getN() {
        return n;
    }
}