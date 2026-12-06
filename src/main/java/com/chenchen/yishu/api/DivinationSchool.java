package com.chenchen.yishu.api;

import com.chenchen.yishu.calendar.YishuCalendar;
import com.chenchen.yishu.core.YishuRandom;

/**
 * 术数门派 —— 附属模组（addon mod）可实现的扩展点。
 *
 * <p>易枢把「一门术数」抽象成一个接口：只要实现 {@link #key()}（稳定英文 key）、
 * {@link #zh()}（中文名）、{@link #note()}（一句描述）和 {@link #read}（起卦逻辑），
 * 再注册进 {@link YishuRegistries#SCHOOL}，就能被 {@code /yishu oracle <key>}
 * 与所有上层系统识别，和内置门派完全平权。
 *
 * <p>{@link #read} 收到的 {@link YishuRandom} 已经由「世界种子 + 门派 + 问者 + 时刻」
 * 派生好 —— 同一个种子、同一时刻、同一问者，结果永远一致，可复现、可分享。
 * 这也是易枢所有术数共享的底层约定。
 */
public interface DivinationSchool {

    /** 稳定英文 key，用于指令参数与本地化键（{@code school.yishu.<key>}）。 */
    String key();

    /** 中文名。 */
    String zh();

    /** 一句门派定位。 */
    String note();

    /** 本地化键（资源包可覆盖门派名与描述）。 */
    default String translationKey() {
        return "school.yishu." + key();
    }

    /**
     * 起一次解读。
     *
     * @param worldSeed 世界种子（部分门派如太乙需要它做确定性的干支推演）
     * @param random    已按（种子 + 门派 + 问者 + 时刻）派生好的随机流，用它保证可复现
     * @param subject   求测对象（通常是玩家名、物品名或村庄名）
     * @param moment    当下黄历时刻（节气、值日星宿、时辰等）
     */
    DivinationVerdict read(long worldSeed, YishuRandom random, String subject,
                           YishuCalendar.Moment moment);
}
