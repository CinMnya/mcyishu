package com.chenchen.yishu.api;

import java.util.List;

/**
 * 一次术数解读的结果。
 *
 * @param school   产出这份解读的门派
 * @param title    面板标题
 * @param lines    面板正文（可含 § 颜色码）
 * @param blessing 供上层机制使用的系数（-1 凶 ~ +1 吉），不是惩罚值
 */
public record DivinationVerdict(DivinationSchool school, String title, List<String> lines,
                                double blessing) {

    public static DivinationVerdict of(DivinationSchool school, String title, List<String> lines,
                                       double blessing) {
        return new DivinationVerdict(school, title, lines, blessing);
    }
}
