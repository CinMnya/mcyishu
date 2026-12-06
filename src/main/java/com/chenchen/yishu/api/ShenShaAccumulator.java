package com.chenchen.yishu.api;

/**
 * 神煞效果累加器 —— 把「吉凶」翻译成可玩的数字。
 *
 * <p>所有系数以 1.0 为基准（中性），神煞通过 {@code adjust*} 做加减：
 * 贸易系数越小越让利、掉落系数越大越丰、威胁系数越小越安全。
 * 累加器是可变对象，供 {@link ShenShaMark#contribute} 逐枚写入，最后一次性读出。
 */
public final class ShenShaAccumulator {

    private double trade = 1.0;
    private double loot = 1.0;
    private double speed = 1.0;
    private double incoming = 1.0;
    private double xp = 1.0;
    private double threat = 1.0;

    /** 贸易折扣：越小越让利。 */
    public void adjustTrade(double delta) {
        trade += delta;
    }

    /** 掉落加成：越大越丰。 */
    public void adjustLoot(double delta) {
        loot += delta;
    }

    /** 移速：越大越快。 */
    public void adjustSpeed(double delta) {
        speed += delta;
    }

    /** 受伤：越大越疼。 */
    public void adjustIncoming(double delta) {
        incoming += delta;
    }

    /** 经验：越大越足。 */
    public void adjustXp(double delta) {
        xp += delta;
    }

    /** 威胁：越大越危险。 */
    public void adjustThreat(double delta) {
        threat += delta;
    }

    public double trade() {
        return trade;
    }

    public double loot() {
        return loot;
    }

    public double speed() {
        return speed;
    }

    public double incoming() {
        return incoming;
    }

    public double xp() {
        return xp;
    }

    public double threat() {
        return threat;
    }
}
