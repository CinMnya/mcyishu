package com.chenchen.yishu.api;

import com.chenchen.yishu.YishuMod;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 易枢的自定义注册表 —— 附属模组扩展内容的「总插槽」。
 *
 * <p>这里定义了八张注册表，覆盖易枢所有值得被扩展的内容维度：
 * <ul>
 *   <li>{@link #SCHOOL}：术数门派（{@link DivinationSchool}）；</li>
 *   <li>{@link #SHENSHA}：神煞（{@link ShenShaMark}）；</li>
 *   <li>{@link #ALMANAC}：黄历宜忌条目（{@link AlmanacEntry}）；</li>
 *   <li>{@link #DREAM}：梦境（{@link DreamEntry}）；</li>
 *   <li>{@link #FACE}：面相（{@link FaceEntry}）；</li>
 *   <li>{@link #RUIN}：遗迹（{@link RuinEntry}）；</li>
 *   <li>{@link #FORMATION}：阵法（{@link FormationEntry}）；</li>
 *   <li>{@link #WARD}：镇物（{@link WardEntry}）。</li>
 * </ul>
 *
 * <p>用法（附属模组）：
 * <pre>{@code
 * Registry.register(YishuRegistries.FORMATION,
 *     Identifier.fromNamespaceAndPath("myaddon", "jiugong"),
 *     new MyFormation());
 * }</pre>
 *
 * <p>注册表用 {@link FabricRegistryBuilder#create} 构建（26.x 里旧版的
 * {@code createSimple} 已改名 {@code create}），并随模组主类加载即就位。
 * 附属模组通过 {@code depends} 声明对 {@code yishu} 的依赖即可直接调用。
 */
public final class YishuRegistries {

    private YishuRegistries() {
    }

    public static final ResourceKey<Registry<DivinationSchool>> SCHOOL_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("divination_school"));
    public static final ResourceKey<Registry<ShenShaMark>> SHENSHA_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("shensha"));
    public static final ResourceKey<Registry<AlmanacEntry>> ALMANAC_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("almanac"));
    public static final ResourceKey<Registry<DreamEntry>> DREAM_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("dream"));
    public static final ResourceKey<Registry<FaceEntry>> FACE_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("face"));
    public static final ResourceKey<Registry<RuinEntry>> RUIN_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("ruin"));
    public static final ResourceKey<Registry<FormationEntry>> FORMATION_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("formation"));
    public static final ResourceKey<Registry<WardEntry>> WARD_KEY =
            ResourceKey.createRegistryKey(YishuMod.id("ward"));

    public static final Registry<DivinationSchool> SCHOOL =
            FabricRegistryBuilder.<DivinationSchool>create(SCHOOL_KEY).buildAndRegister();
    public static final Registry<ShenShaMark> SHENSHA =
            FabricRegistryBuilder.<ShenShaMark>create(SHENSHA_KEY).buildAndRegister();
    public static final Registry<AlmanacEntry> ALMANAC =
            FabricRegistryBuilder.<AlmanacEntry>create(ALMANAC_KEY).buildAndRegister();
    public static final Registry<DreamEntry> DREAM =
            FabricRegistryBuilder.<DreamEntry>create(DREAM_KEY).buildAndRegister();
    public static final Registry<FaceEntry> FACE =
            FabricRegistryBuilder.<FaceEntry>create(FACE_KEY).buildAndRegister();
    public static final Registry<RuinEntry> RUIN =
            FabricRegistryBuilder.<RuinEntry>create(RUIN_KEY).buildAndRegister();
    public static final Registry<FormationEntry> FORMATION =
            FabricRegistryBuilder.<FormationEntry>create(FORMATION_KEY).buildAndRegister();
    public static final Registry<WardEntry> WARD =
            FabricRegistryBuilder.<WardEntry>create(WARD_KEY).buildAndRegister();

    /** 触发本类静态初始化（注册表在类加载时即已 buildAndRegister）。 */
    public static void init() {
    }

    // ==================================================================== 术数门派

    /** 按 key / 短名 / 完整 id 查一门术数。 */
    public static DivinationSchool school(String key) {
        String normalized = normalize(key);
        for (DivinationSchool school : SCHOOL) {
            Identifier id = SCHOOL.getKey(school);
            if (school.key().equalsIgnoreCase(normalized)
                    || id.getPath().equals(normalized)
                    || id.toString().equals(normalized)) {
                return school;
            }
        }
        return null;
    }

    /** 全部门派（含附属模组注册的）。 */
    public static List<DivinationSchool> schools() {
        List<DivinationSchool> list = new ArrayList<>();
        for (DivinationSchool school : SCHOOL) {
            list.add(school);
        }
        return list;
    }

    // ==================================================================== 神煞

    /** 全部神煞（含附属模组/数据包注册的）。 */
    public static List<ShenShaMark> shenShaMarks() {
        List<ShenShaMark> list = new ArrayList<>();
        for (ShenShaMark mark : SHENSHA) {
            list.add(mark);
        }
        return list;
    }

    /** 按 key / 短名 / 完整 id 查一枚神煞。 */
    public static ShenShaMark shenSha(String key) {
        String normalized = normalize(key);
        for (ShenShaMark mark : SHENSHA) {
            Identifier id = SHENSHA.getKey(mark);
            if (mark.key().equalsIgnoreCase(normalized)
                    || id.getPath().equals(normalized)
                    || id.toString().equals(normalized)) {
                return mark;
            }
        }
        return null;
    }

    // ==================================================================== 黄历宜忌

    /** 全部宜忌条目（含附属模组注册的）。 */
    public static List<AlmanacEntry> almanacEntries() {
        List<AlmanacEntry> list = new ArrayList<>();
        for (AlmanacEntry entry : ALMANAC) {
            list.add(entry);
        }
        return list;
    }

    // ==================================================================== 梦境

    /** 全部梦境（含附属模组注册的）。 */
    public static List<DreamEntry> dreams() {
        List<DreamEntry> list = new ArrayList<>();
        for (DreamEntry dream : DREAM) {
            list.add(dream);
        }
        return list;
    }

    // ==================================================================== 面相

    /** 全部面相（含附属模组注册的）。 */
    public static List<FaceEntry> faces() {
        List<FaceEntry> list = new ArrayList<>();
        for (FaceEntry face : FACE) {
            list.add(face);
        }
        return list;
    }

    // ==================================================================== 遗迹

    /** 全部遗迹（含附属模组注册的）。 */
    public static List<RuinEntry> ruins() {
        List<RuinEntry> list = new ArrayList<>();
        for (RuinEntry ruin : RUIN) {
            list.add(ruin);
        }
        return list;
    }

    /** 按 key / 短名 / 完整 id 查一处遗迹。 */
    public static RuinEntry ruin(String key) {
        String normalized = normalize(key);
        for (RuinEntry ruin : RUIN) {
            Identifier id = RUIN.getKey(ruin);
            if (ruin.key().equalsIgnoreCase(normalized)
                    || id.getPath().equals(normalized)
                    || id.toString().equals(normalized)) {
                return ruin;
            }
        }
        return null;
    }

    // ==================================================================== 阵法

    /** 全部阵法（含附属模组注册的）。 */
    public static List<FormationEntry> formations() {
        List<FormationEntry> list = new ArrayList<>();
        for (FormationEntry formation : FORMATION) {
            list.add(formation);
        }
        return list;
    }

    /** 按 key / 短名 / 完整 id 查一种阵法。 */
    public static FormationEntry formation(String key) {
        String normalized = normalize(key);
        for (FormationEntry formation : FORMATION) {
            Identifier id = FORMATION.getKey(formation);
            if (formation.key().equalsIgnoreCase(normalized)
                    || id.getPath().equals(normalized)
                    || id.toString().equals(normalized)) {
                return formation;
            }
        }
        return null;
    }

    // ==================================================================== 镇物

    /** 全部镇物（含附属模组注册的）。 */
    public static List<WardEntry> wards() {
        List<WardEntry> list = new ArrayList<>();
        for (WardEntry ward : WARD) {
            list.add(ward);
        }
        return list;
    }

    /** 按 key / 短名 / 完整 id 查一种镇物。 */
    public static WardEntry ward(String key) {
        String normalized = normalize(key);
        for (WardEntry ward : WARD) {
            Identifier id = WARD.getKey(ward);
            if (ward.key().equalsIgnoreCase(normalized)
                    || id.getPath().equals(normalized)
                    || id.toString().equals(normalized)) {
                return ward;
            }
        }
        return null;
    }

    private static String normalize(String key) {
        return key == null ? "" : key.trim().toLowerCase(Locale.ROOT);
    }
}
