package com.chenchen.yishu.fate;

import com.chenchen.yishu.api.ShenShaAccumulator;
import com.chenchen.yishu.api.ShenShaMark;
import com.chenchen.yishu.api.YishuEvents;
import com.chenchen.yishu.api.YishuRegistries;
import com.chenchen.yishu.fate.GanZhi.Gan;
import com.chenchen.yishu.fate.GanZhi.WuXing;
import com.chenchen.yishu.fate.GanZhi.Zhi;

import java.util.ArrayList;
import java.util.List;

/**
 * 易枢 · 神煞 —— 命盘上的「标记点」。
 *
 * <p>神煞不是独立的判断体系，而是<b>标签</b>：它会告诉你「这个人身上带着什么味道」。
 * 比如带天乙贵人的命，走到哪都有人帮；带驿马的人注定奔波；带羊刃的人脾气锐利。
 * 在模组里，神煞被映射成具体的玩法倾向 —— 见 {@link #effects(java.util.List)}。
 *
 * <p>自「附加包化」后，{@link Mark} 实现 {@link ShenShaMark} 接口并注册进
 * {@link YishuRegistries#SHENSHA}。命中判定（{@code matches}）与效果贡献
 * （{@code contribute}）都收进接口方法里；附属模组只要实现同一接口并注册，
 * 就能让新神煞完整接入命盘生成、命书导出与命盘界面 —— 与内置神煞完全平权。
 * 效果累加后再过 {@link YishuEvents#SHENSHA_CONTRIBUTE} 钩子，供附属模组做组合修正。
 *
 * <p>所有查表规则都是传统术数里最通行的那一版（以日干查者、以年支三合查者），
 * 写成静态表而不是公式，就是为了让人一眼能核对。
 */
public final class ShenSha {

    private ShenSha() {
    }

    /**
     * 一个神煞（内置实现）。
     *
     * @param key     稳定标识（用于本地化键 {@code shensha.yishu.<key>}）
     * @param name    中文名
     * @param auspice +1 吉 / 0 中性 / -1 凶
     * @param note    一句解释
     */
    public record Mark(String key, String name, int auspice, String note) implements ShenShaMark {

        @Override
        public boolean matches(Bazi bazi) {
            List<Zhi> branches = branchesOf(bazi);
            Gan dayMaster = bazi.dayMaster();
            Zhi anchor = bazi.year().zhi();
            return switch (key) {
                case "tianyi" -> branches.contains(anyOf(tianYi(dayMaster), branches));
                case "wenchang" -> branches.contains(wenChang(dayMaster));
                case "lushen" -> branches.contains(luShen(dayMaster));
                case "yangren" -> branches.contains(yangRen(dayMaster));
                case "taohua" -> branches.contains(taoHua(anchor));
                case "yima" -> branches.contains(yiMa(anchor));
                case "huagai" -> branches.contains(huaGai(anchor));
                case "jiesha" -> branches.contains(jieSha(anchor));
                case "wangshen" -> branches.contains(wangShen(anchor));
                // 将星走 {@link #jiangXingIf} 单独路径，不参与自动遍历
                default -> false;
            };
        }

        @Override
        public void contribute(ShenShaAccumulator acc) {
            switch (key) {
                case "tianyi" -> acc.adjustTrade(-0.06);
                case "wenchang" -> acc.adjustXp(0.10);
                case "lushen" -> acc.adjustLoot(0.08);
                case "jiangxing" -> acc.adjustThreat(-0.05);
                case "huagai" -> acc.adjustXp(0.05);
                case "yangren" -> {
                    acc.adjustIncoming(0.10);
                    acc.adjustThreat(0.05);
                }
                case "jiesha" -> acc.adjustLoot(-0.08);
                case "wangshen" -> acc.adjustThreat(0.10);
                case "taohua" -> acc.adjustThreat(0.06);
                case "yima" -> acc.adjustSpeed(0.05);
                default -> {
                }
            }
        }
    }

    // ---- 吉神 ----
    public static final Mark TIAN_YI = new Mark("tianyi", "天乙贵人", 1, "命中带贵，遇难有人相扶，交易更易得让价");
    public static final Mark WEN_CHANG = new Mark("wenchang", "文昌贵人", 1, "聪慧好学，附魔与解读卦象更省力");
    public static final Mark LU_SHEN = new Mark("lushen", "禄神", 1, "衣食自来，采集与掉落略有加成");
    public static final Mark JIANG_XING = new Mark("jiangxing", "将星", 1, "统御之才，同伴生物更易跟随");
    public static final Mark HUA_GAI = new Mark("huagai", "华盖", 1, "孤高有才艺，独处时悟性更佳");

    // ---- 凶煞 ----
    public static final Mark YANG_REN = new Mark("yangren", "羊刃", -1, "性烈易折，攻击更狠但受伤更重");
    public static final Mark JIE_SHA = new Mark("jiesha", "劫煞", -1, "多意外之失，被抢夺与被爆的几率上升");
    public static final Mark WANG_SHEN = new Mark("wangshen", "亡神", -1, "易迷路、易中埋伏，探索时风险更高");
    public static final Mark TAO_HUA = new Mark("taohua", "桃花", 0, "人缘极佳，但夜里也更容易招惹是非");
    public static final Mark YI_MA = new Mark("yima", "驿马", 0, "注定奔波，移动更快、跑图更省力");

    private static final List<Mark> BUILTIN = List.of(
            TIAN_YI, WEN_CHANG, LU_SHEN, JIANG_XING, HUA_GAI,
            YANG_REN, JIE_SHA, WANG_SHEN, TAO_HUA, YI_MA);

    /** 内置神煞（注册进注册表用）。 */
    public static List<Mark> builtin() {
        return BUILTIN;
    }

    /** 全部神煞（含附属模组/数据包注册的）。 */
    public static List<ShenShaMark> all() {
        return YishuRegistries.shenShaMarks();
    }

    // ==================================================================== 查表

    /** 天乙贵人（以日干查）。 */
    private static Zhi[] tianYi(Gan dayMaster) {
        return switch (dayMaster) {
            case JIA, WU, GENG -> new Zhi[]{Zhi.CHOU, Zhi.WEI};
            case YI, JI -> new Zhi[]{Zhi.ZI, Zhi.SHEN};
            case BING, DING -> new Zhi[]{Zhi.HAI, Zhi.YOU};
            case REN, GUI -> new Zhi[]{Zhi.MAO, Zhi.SI};
            case XIN -> new Zhi[]{Zhi.WU, Zhi.YIN};
        };
    }

    /** 文昌贵人（以日干查）。 */
    private static Zhi wenChang(Gan dayMaster) {
        return switch (dayMaster) {
            case JIA -> Zhi.SI;
            case YI -> Zhi.WU;
            case BING, WU -> Zhi.SHEN;
            case DING, JI -> Zhi.YOU;
            case GENG -> Zhi.HAI;
            case XIN -> Zhi.ZI;
            case REN -> Zhi.YIN;
            case GUI -> Zhi.MAO;
        };
    }

    /** 禄神（以日干查）。 */
    private static Zhi luShen(Gan dayMaster) {
        return switch (dayMaster) {
            case JIA -> Zhi.YIN;
            case YI -> Zhi.MAO;
            case BING, WU -> Zhi.SI;
            case DING, JI -> Zhi.WU;
            case GENG -> Zhi.SHEN;
            case XIN -> Zhi.YOU;
            case REN -> Zhi.HAI;
            case GUI -> Zhi.ZI;
        };
    }

    /** 羊刃（以日干查）。 */
    private static Zhi yangRen(Gan dayMaster) {
        return switch (dayMaster) {
            case JIA -> Zhi.MAO;
            case YI -> Zhi.CHEN;
            case BING, WU -> Zhi.WU;
            case DING, JI -> Zhi.WEI;
            case GENG -> Zhi.YOU;
            case XIN -> Zhi.XU;
            case REN -> Zhi.ZI;
            case GUI -> Zhi.CHOU;
        };
    }

    /** 三合局定位：由年支定「组」，再映射到目标地支。 */
    private static Zhi trineTarget(Zhi anchor, Zhi shenZiChen, Zhi yinWuXu, Zhi siYouChou, Zhi haiMaoWei) {
        return switch (anchor) {
            case SHEN, ZI, CHEN -> shenZiChen;
            case YIN, WU, XU -> yinWuXu;
            case SI, YOU, CHOU -> siYouChou;
            case HAI, MAO, WEI -> haiMaoWei;
        };
    }

    private static Zhi taoHua(Zhi anchor) {
        return trineTarget(anchor, Zhi.YOU, Zhi.MAO, Zhi.WU, Zhi.ZI);
    }

    private static Zhi yiMa(Zhi anchor) {
        return trineTarget(anchor, Zhi.YIN, Zhi.SHEN, Zhi.HAI, Zhi.SI);
    }

    private static Zhi huaGai(Zhi anchor) {
        return trineTarget(anchor, Zhi.CHEN, Zhi.XU, Zhi.CHOU, Zhi.WEI);
    }

    private static Zhi jieSha(Zhi anchor) {
        return trineTarget(anchor, Zhi.SI, Zhi.HAI, Zhi.YIN, Zhi.SHEN);
    }

    private static Zhi wangShen(Zhi anchor) {
        return trineTarget(anchor, Zhi.HAI, Zhi.SI, Zhi.SHEN, Zhi.YIN);
    }

    // ==================================================================== 推算

    private static List<Zhi> branchesOf(Bazi bazi) {
        return List.of(
                bazi.year().zhi(), bazi.month().zhi(), bazi.day().zhi(), bazi.hour().zhi());
    }

    /**
     * 推一盘八字的神煞。
     *
     * <p>遍历注册表里全部神煞（内置 + 附属模组/数据包注册的），
     * 逐枚按 {@code matches} 判定是否命中。
     */
    public static List<ShenShaMark> of(Bazi bazi) {
        List<ShenShaMark> result = new ArrayList<>();
        for (ShenShaMark mark : YishuRegistries.shenShaMarks()) {
            if (mark.matches(bazi)) {
                result.add(mark);
            }
        }
        return result;
    }

    /** 天乙贵人有两个落点，只要命中其一即可。 */
    private static Zhi anyOf(Zhi[] candidates, List<Zhi> branches) {
        for (Zhi candidate : candidates) {
            if (branches.contains(candidate)) {
                return candidate;
            }
        }
        return candidates[0];
    }

    /** 将星：以年支三合局的「中神」为准（三合局的第二个字）。 */
    public static Mark jiangXingIf(Bazi bazi) {
        Zhi anchor = bazi.year().zhi();
        Zhi target = trineTarget(anchor, Zhi.ZI, Zhi.WU, Zhi.YOU, Zhi.MAO);
        return branchesOf(bazi).contains(target) ? JIANG_XING : null;
    }

    // ==================================================================== 效果

    /**
     * 神煞在模组里的具体效果。
     *
     * <p>把「吉凶」翻译成可玩的数字，是这套系统能落地的关键。这里只列会被实际读取的项，
     * 没有被读到的神煞就只是命盘上的一行字 —— 那也是有价值的（它是社交谈资）。
     */
    public record Effects(double tradeDiscount, double lootBonus, double speedBonus,
                          double incomingDamage, double xpBonus, double mobThreat) {
    }

    public static Effects effects(List<ShenShaMark> marks) {
        ShenShaAccumulator acc = new ShenShaAccumulator();
        for (ShenShaMark mark : marks) {
            mark.contribute(acc);
        }
        YishuEvents.SHENSHA_CONTRIBUTE.invoker().contribute(marks, acc);
        return new Effects(acc.trade(), acc.loot(), acc.speed(), acc.incoming(), acc.xp(), acc.threat());
    }

    /** 神煞命中的五行提示：太多凶煞时命盘偏「浊」。 */
    public static WuXing dominantFlavor(List<ShenShaMark> marks) {
        int negative = 0;
        for (ShenShaMark mark : marks) {
            if (mark.auspice() < 0) {
                negative++;
            }
        }
        return negative >= 3 ? WuXing.TU : WuXing.JIN;
    }
}
