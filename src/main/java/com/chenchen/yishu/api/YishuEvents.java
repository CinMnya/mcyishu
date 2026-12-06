package com.chenchen.yishu.api;

import com.chenchen.yishu.calendar.YishuCalendar;
import com.chenchen.yishu.core.YishuRandom;
import com.chenchen.yishu.liuyao.Divination;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.List;

/**
 * 易枢的事件钩子 —— 附属模组在关键节点「插一脚」的入口。
 *
 * <p>与 Fabric 官方事件一致：用 {@link EventFactory#createArrayBacked} 定义，
 * 附属模组通过 {@code YishuEvents.XXX.register(...)} 订阅，语义为消息订阅。
 * 事件全部在服务端权威侧触发，客户端只做展示。
 */
public final class YishuEvents {

    private YishuEvents() {
    }

    /**
     * 术数解读钩子。
     *
     * <p>在「默认解读」之前触发。回调返回非 {@code null} 即<b>接管</b>这次解读，
     * 用返回值替换默认结果；返回 {@code null} 则交回给门派自己的 {@code read}。
     * 可用于：给内置门派加彩蛋、按玩家状态改写结果、记录统计等。
     */
    @FunctionalInterface
    public interface SchoolRead {
        DivinationVerdict read(DivinationSchool school, long worldSeed, YishuRandom random,
                               String subject, YishuCalendar.Moment moment);
    }

    public static final Event<SchoolRead> SCHOOL_READ = EventFactory.createArrayBacked(
            SchoolRead.class,
            callbacks -> (school, worldSeed, random, subject, moment) -> {
                for (SchoolRead callback : callbacks) {
                    DivinationVerdict verdict = callback.read(school, worldSeed, random,
                            subject, moment);
                    if (verdict != null) {
                        return verdict;
                    }
                }
                return null;
            });

    /**
     * 神煞效果贡献钩子。
     *
     * <p>在「已命中的神煞全部贡献完之后」触发，附属模组可以再往累加器里补一笔，
     * 或基于命中集合做额外计算。用于：跨神煞的组合效果、按维度/年份修正等。
     */
    @FunctionalInterface
    public interface ShenShaContribute {
        void contribute(List<ShenShaMark> marks, ShenShaAccumulator acc);
    }

    public static final Event<ShenShaContribute> SHENSHA_CONTRIBUTE =
            EventFactory.createArrayBacked(
                    ShenShaContribute.class,
                    callbacks -> (marks, acc) -> {
                        for (ShenShaContribute callback : callbacks) {
                            callback.contribute(marks, acc);
                        }
                    });

    /**
     * 功德增量钩子。
     *
     * <p>在「内置善恶规则判定之后」触发，附属模组可对同一事件<b>追加</b>功德值（可正可负）。
     * 回调返回 {@code null} 表示不贡献；多个回调的返回值累加后统一计入。
     * {@code action} 标识触发场景：{@code cure_zombie}（金苹果点化僵尸村民）、
     * {@code feed_animal}（喂牲畜）、{@code kill_villager}（杀村民/铁傀儡）、
     * {@code kill_spirit}（杀灵兽）、{@code kill_animal}（杀牲畜）。
     */
    @FunctionalInterface
    public interface MeritDelta {
        Integer delta(ServerPlayer player, Entity entity, String action);
    }

    public static final Event<MeritDelta> MERIT_DELTA = EventFactory.createArrayBacked(
            MeritDelta.class,
            callbacks -> (player, entity, action) -> {
                Integer total = null;
                for (MeritDelta callback : callbacks) {
                    Integer delta = callback.delta(player, entity, action);
                    if (delta != null) {
                        total = total == null ? delta : total + delta;
                    }
                }
                return total;
            });

    /**
     * 反噬表现通知钩子。
     *
     * <p>在「内置反噬表现落地之后」触发（{@code NONE} 档不触发），附属模组可为
     * 现有反噬档位追加额外的视觉 / 效果表现。这是纯通知语义，不接管内置逻辑。
     */
    @FunctionalInterface
    public interface BacklashApply {
        void apply(ServerLevel level, ServerPlayer player, Divination.Backlash backlash);
    }

    public static final Event<BacklashApply> BACKLASH_APPLY = EventFactory.createArrayBacked(
            BacklashApply.class,
            callbacks -> (level, player, backlash) -> {
                for (BacklashApply callback : callbacks) {
                    callback.apply(level, player, backlash);
                }
            });
}
