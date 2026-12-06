package com.chenchen.yishu.api;

import com.chenchen.yishu.fate.GanZhi.WuXing;

/**
 * 遗迹 —— 附属模组可新增的一处「专属遗迹」。
 *
 * <p>易枢给各维度安排了一组遗迹，每处都有确定性坐标、独立命盘与机关原理。
 * 这里把「一处遗迹」抽象成接口：{@link #key()}（稳定标识）、{@link #zh()}（名称）、
 * {@link #group()}（所属维度组）、{@link #mechanism()}（机关原理）、
 * {@link #catalyst()}（激活主属性）、{@link #rewardZh()}（奖励说明）与
 * {@link #requiresDayHexagram()}（是否要求当日卦象）。注册进
 * {@link YishuRegistries#RUIN} 后即进入遗迹生成体系，与内置遗迹平权。
 *
 * <p>{@link #group()} 取小写维度组名：{@code "overworld"} / {@code "nether"} / {@code "end"}。
 */
public interface RuinEntry {

    /** 稳定英文 key。 */
    String key();

    /** 名称。 */
    String zh();

    /** 所属维度组：{@code "overworld"} / {@code "nether"} / {@code "end"}。 */
    String group();

    /** 机关原理（给玩家看的说明）。 */
    String mechanism();

    /** 激活所需的主属性（五行）。 */
    WuXing catalyst();

    /** 奖励说明。 */
    String rewardZh();

    /** 是否要求「今日卦象」满足条件才能开启。 */
    boolean requiresDayHexagram();
}
