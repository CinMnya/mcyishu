package com.chenchen.yishu.api;

/**
 * 黄历宜忌条目 —— 附属模组可新增的「宜 / 忌」事项。
 *
 * <p>易枢的每日黄历由一组宜忌条目拼成：每天从「宜」里抽几条、从「忌」里抽几条。
 * 这里把「一条宜忌」抽象成接口：只要实现 {@link #key()}（稳定英文 key）、
 * {@link #zh()}（中文名）、{@link #favorable()}（宜或忌）与 {@link #magnitude()}（权重），
 * 再注册进 {@link YishuRegistries#ALMANAC}，就能进入每日黄历的候选池，
 * 与内置条目完全平权。
 *
 * <p>{@link #key()} 同时被「动土吉凶」等系统用作匹配键（例如 {@code dig} 动土、
 * {@code bed} 安床），所以第三方新增条目时，key 会自然成为这些系统识别它的凭据。
 */
public interface AlmanacEntry {

    /** 稳定英文 key，用于本地化键与系统匹配（{@code almanac.yishu.<key>}）。 */
    String key();

    /** 中文名（如「动土兴建」「交易买卖」）。 */
    String zh();

    /** {@code true} 为「宜」，{@code false} 为「忌」。 */
    boolean favorable();

    /** 权重（越大越常见，当前实现未严格按权重排序，仅作语义标注）。 */
    int magnitude();

    /** 本地化键（资源包可覆盖条目文案）。 */
    default String translationKey() {
        return "almanac.yishu." + key();
    }

    /** 一条宜忌的展示文本。 */
    default String describe() {
        return (favorable() ? "宜 " : "忌 ") + zh();
    }
}
