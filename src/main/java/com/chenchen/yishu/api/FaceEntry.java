package com.chenchen.yishu.api;

/**
 * 面相 —— 附属模组可新增的一种「面相」。
 *
 * <p>相面镜照村民面相，面相由村民 UUID 定死。这里把「一种面相」抽象成接口：
 * {@link #zh()}（相名）、{@link #desc()}（观相之语）、{@link #luck()}（贵贱分值）。
 * 注册进 {@link YishuRegistries#FACE} 后进入面相池，与内置面相平权。
 *
 * <p>{@code luck() >= 2} 视为「贵人」，潜行照镜可为村民传名招募（走原版好感度通道）。
 */
public interface FaceEntry {

    /** 相名（如「贵相」「富相」）。 */
    String zh();

    /** 观相之语。 */
    String desc();

    /** 贵贱分值（正数为贵，负数为贱）。 */
    int luck();
}
