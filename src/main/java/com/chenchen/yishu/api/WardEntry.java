package com.chenchen.yishu.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

/**
 * 镇物 —— 附属模组可新增的一种「镇物」方块。
 *
 * <p>镇物是立起之后持续镇守一方的东西：镇宅石镇邪，化煞碑化凶地。这里把「一种镇物」
 * 抽象成接口：{@link #key()}（稳定标识）、{@link #zh()}（名称）、{@link #block()}（对应方块）、
 * {@link #radius()}（作用半径）、{@link #neutralizes()}（是否化煞类）与
 * {@link #onTick(ServerLevel, BlockPos)}（周期效果）。注册进 {@link YishuRegistries#WARD} 后，
 * 放置该方块即自动记录位置，并在周期循环里兑现效果。
 *
 * <p>{@code neutralizes() == true} 的镇物会被风水效果系统查询「附近有没有化煞之物」；
 * 其余镇物的 {@code onTick} 负责周期镇守（例如镇邪）。
 */
public interface WardEntry {

    /** 稳定英文 key（用于本地化键 {@code ward.yishu.<key>}）。 */
    String key();

    /** 镇物名。 */
    String zh();

    /** 对应的方块（放置它即触发记录）。 */
    Block block();

    /** 作用半径（方块）。 */
    int radius();

    /** 是否「化煞」类镇物（会被风水评级查询，用于化解凶地）。 */
    boolean neutralizes();

    /** 本地化键（资源包可覆盖镇物名）。 */
    default String translationKey() {
        return "ward.yishu." + key();
    }

    /** 周期效果（默认无操作；镇邪类镇物在此实现）。 */
    default void onTick(ServerLevel level, BlockPos pos) {
    }
}
