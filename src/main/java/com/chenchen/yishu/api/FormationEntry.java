package com.chenchen.yishu.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 阵法 —— 附属模组可新增的一种「阵盘」。
 *
 * <p>阵盘布下的不是方块，是「势」：阵眼记进存档，当日有效，阵内之人得阵法之利。
 * 这里把「一种阵」抽象成接口：{@link #key()}（稳定标识）、{@link #zh()}（名称）与
 * {@link #applyTick(ServerPlayer, ServerLevel, BlockPos)}（周期效果）。注册进
 * {@link YishuRegistries#FORMATION} 后，玩家布下该阵即可走这套周期回调。
 *
 * <p>{@code applyTick} 每 60 刻（与风水效果同一节奏）对站在阵内的玩家触发一次，
 * 实现类自行给玩家挂状态效果或对环境做处理 —— 与内置的八卦阵 / 北斗阵 / 招财阵平权。
 */
public interface FormationEntry {

    /** 稳定英文 key（用于本地化键 {@code formation.yishu.<key>}）。 */
    String key();

    /** 阵名。 */
    String zh();

    /** 本地化键（资源包可覆盖阵名）。 */
    default String translationKey() {
        return "formation.yishu." + key();
    }

    /**
     * 周期效果：对站在阵内的玩家施加一次效果。
     *
     * @param player 阵内玩家
     * @param level  服务端世界
     * @param center 阵眼坐标
     */
    void applyTick(ServerPlayer player, ServerLevel level, BlockPos center);
}
