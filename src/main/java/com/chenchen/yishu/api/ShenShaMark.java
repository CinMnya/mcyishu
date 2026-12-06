package com.chenchen.yishu.api;

import com.chenchen.yishu.fate.Bazi;

/**
 * 神煞 —— 命盘上的「标记点」，附属模组与数据包可实现的扩展点。
 *
 * <p>神煞不是独立判断体系，而是一枚<b>标签</b>：告诉玩家「这个人身上带着什么味道」。
 * 易枢把一枚神煞抽象成两部分：
 * <ul>
 *   <li>{@link #matches(Bazi)} —— 命中判定：给定八字是否带此煞（查表规则）；</li>
 *   <li>{@link #contribute(ShenShaAccumulator)} —— 效果贡献：命中后往累加器里加减玩法系数。</li>
 * </ul>
 * 附属模组实现本接口并注册进 {@link YishuRegistries#SHENSHA}，就能让新神煞完整接入
 * 命盘生成、命书导出与命盘界面 —— 与内置神煞完全平权。
 */
public interface ShenShaMark {

    /** 稳定标识（用于本地化键 {@code shensha.yishu.<key>}）。 */
    String key();

    /** 中文名。 */
    String name();

    /** +1 吉 / 0 中性 / -1 凶。 */
    int auspice();

    /** 一句解释。 */
    String note();

    /** 本地化键（资源包可覆盖神煞名与描述）。 */
    default String translationKey() {
        return "shensha.yishu." + key();
    }

    /** 命中判定：给定八字是否带此煞。默认不命中，由实现类给出查表规则。 */
    default boolean matches(Bazi bazi) {
        return false;
    }

    /** 命中后往累加器里贡献玩法系数（贸易、掉落、速度、受伤、经验、威胁）。 */
    default void contribute(ShenShaAccumulator acc) {
    }
}
