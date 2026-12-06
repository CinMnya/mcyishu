package com.chenchen.yishu.api;

/**
 * 梦境 —— 附属模组可新增的一场「梦」。
 *
 * <p>玩家睡醒那一刻起梦，梦象由「种子 + 玩家 + 当日」纯函数推出。这里把「一场梦」
 * 抽象成接口：{@link #sign()}（梦境景象）、{@link #explain()}（解梦之语）、
 * {@link #lucky()}（吉梦）、{@link #ominous()}（凶梦）。注册进
 * {@link YishuRegistries#DREAM} 后即可进入每日梦象池，与内置梦境平权。
 *
 * <p>吉梦晨起得 buff 并记小功德；凶梦留下「心魔」，当夜化形来劫；其余为平梦。
 * 第三方只需声明这四项，机制层自动按 {@code lucky/ominous} 兑现效果。
 */
public interface DreamEntry {

    /** 梦境景象（如「梦见白鹤衔书落庭前」）。 */
    String sign();

    /** 解梦之语。 */
    String explain();

    /** 是否吉梦。 */
    boolean lucky();

    /** 是否凶梦（会招心魔）。 */
    boolean ominous();
}
