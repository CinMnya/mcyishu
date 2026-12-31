# 易枢附加包开发指南（Addon & Resource / Data Pack）

易枢（Yishu）从 `1.2.0` 起开放了**附加包**能力。任何开发者都可以在不改易枢源码的前提下，
用三种方式扩展它——按「要不要写代码」从轻到重排列：

| 方式 | 要不要写 Java | 能做什么 | 入口 |
|---|---|---|---|
| **资源包**（resource pack） | 不用 | 换贴图、换模型、改文案、加音效 | `assets/yishu/...` |
| **数据包**（data pack） | 不用 | 加配方、掉落、标签、结构、成就、维度 | `data/yishu/...` |
| **附属 mod**（addon mod） | 要 | 加新术数门派、新神煞、新逻辑、挂事件 | `com.chenchen.yishu.api` |

两份可直接开工的现成附属模组，源码与文档都在 GitHub：

- [易枢·问卦](https://github.com/CinMnya/yishu-addon-example)：门派、神煞、自定义方块与物品
- [易枢·文昌](https://github.com/CinMnya/yishu-addon-fengshui)：镇物、阵法、黄历宜忌、梦境、面相、遗迹与事件钩子

---

## 一、附属 mod（代码级扩展）——核心

易枢把八类最值得扩展的内容做成了**自定义注册表 + 接口**，位于 `com.chenchen.yishu.api`：

| 注册表 | 元素类型 | 用途 |
|---|---|---|
| `YishuRegistries.SCHOOL` | `DivinationSchool` | 术数门派 |
| `YishuRegistries.SHENSHA` | `ShenShaMark` | 神煞 |
| `YishuRegistries.ALMANAC` | `AlmanacEntry` | 黄历宜忌条目 |
| `YishuRegistries.DREAM` | `DreamEntry` | 梦境 |
| `YishuRegistries.FACE` | `FaceEntry` | 面相 |
| `YishuRegistries.RUIN` | `RuinEntry` | 遗迹 |
| `YishuRegistries.FORMATION` | `FormationEntry` | 阵法 |
| `YishuRegistries.WARD` | `WardEntry` | 镇物 |

事件钩子统一在 `YishuEvents`：解读接管、神煞累加、功德增量、反噬表现。

### 1. 让附属 mod 依赖易枢

先把易枢发布到本地 Maven（在易枢工程根目录执行）：

```bash
./gradlew publishToMavenLocal
```

然后在附属 mod 的 `build.gradle` 里加依赖：

```groovy
repositories {
    mavenLocal()   // 开发期从本地拿；正式发布可换 GitHub Packages
}

dependencies {
    // 坐标格式：com.chenchen.yishu:yishu:<版本>，版本与 gradle.properties 的 mod_version 一致
    // 26.x 已弃用 modImplementation，统一用普通 implementation
    implementation "com.chenchen.yishu:yishu:1.2.0+26.2"
}
```

并在 `fabric.mod.json` 声明依赖：

```json
{
  "depends": {
    "fabricloader": ">=0.19.5",
    "minecraft": ">=26.2",
    "java": ">=25",
    "yishu": ">=1.2.0"
  }
}
```

> 注意：易枢目标版本是 **MC 26.2（未混淆，Mojang 官方名）+ Java 25**。
> 附属 mod 必须用同一套环境，否则 `Unsupported class file major version` 或符号对不上。

### 2. 注册一门新术数门派

实现 `DivinationSchool` 接口，注册进 `YishuRegistries.SCHOOL`，即可被 `/yishu oracle <key>` 识别，
和内置门派完全平权：

```java
package com.example.myaddon;

import com.chenchen.yishu.api.DivinationSchool;
import com.chenchen.yishu.api.DivinationVerdict;
import com.chenchen.yishu.api.YishuRegistries;
import com.chenchen.yishu.calendar.YishuCalendar;
import com.chenchen.yishu.core.YishuRandom;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.List;

public class MyAddon implements ModInitializer {

    @Override
    public void onInitialize() {
        // 注册进易枢的门派注册表
        Registry.register(YishuRegistries.SCHOOL,
                Identifier.fromNamespaceAndPath("myaddon", "ziwei_pro"),
                new ZiWeiProSchool());
    }

    /** 一门新术数：紫微进阶（示例）。 */
    public static final class ZiWeiProSchool implements DivinationSchool {

        @Override
        public String key() {
            return "ziwei_pro";              // /yishu oracle ziwei_pro
        }

        @Override
        public String zh() {
            return "紫微进阶";
        }

        @Override
        public String note() {
            return "给紫微盘叠一层大限流年（示例门派）";
        }

        @Override
        public DivinationVerdict read(long worldSeed, YishuRandom random,
                                      String subject, YishuCalendar.Moment moment) {
            int palace = random.nextInt(1, 13);
            return DivinationVerdict.of(this, "紫微进阶 · " + subject, List.of(
                    "大限落 §b第 " + palace + "§f 宫，流年 " + moment.solarTermText() + "。",
                    "§7这是附属 mod 注册的术数，与内置门派共用同一套种子派生。"),
                    palace >= 8 ? 0.5D : -0.1D);
        }
    }
}
```

关键约定：
- `key()` 是稳定英文 key，用于指令参数与本地化键 `school.<modid>.<key>`；
- `read(...)` 收到的 `YishuRandom` 已按（世界种子 + 门派 + 问者 + 时刻）派生好，
  用它取随机数就能保证**同种子同刻同结果**；
- `blessing()` 是给上层机制用的系数（-1 凶 ~ +1 吉），不是惩罚值。

### 3. 注册一枚新神煞

实现 `ShenShaMark` 接口：`matches()` 负责「命中判定」，`contribute()` 负责「效果贡献」。

```java
import com.chenchen.yishu.api.ShenShaAccumulator;
import com.chenchen.yishu.api.ShenShaMark;
import com.chenchen.yishu.api.YishuRegistries;
import com.chenchen.yishu.fate.Bazi;
import com.chenchen.yishu.fate.GanZhi;

/** 一枚自定义神煞：魁罡（示例）。 */
public final class KuiGang implements ShenShaMark {

    @Override public String key() { return "kuigang"; }
    @Override public String name() { return "魁罡"; }
    @Override public int auspice() { return 0; }          // 0 中性
    @Override public String note() { return "命带魁罡，胆识过人但易招是非（示例）"; }

    /** 命中判定：日主为庚即算带煞。 */
    @Override
    public boolean matches(Bazi bazi) {
        return bazi.dayMaster() == GanZhi.Gan.GENG;
    }

    /** 效果贡献：威胁 +8%。 */
    @Override
    public void contribute(ShenShaAccumulator acc) {
        acc.adjustThreat(0.08);
    }
}
```

注册方式与门派一致：

```java
Registry.register(YishuRegistries.SHENSHA,
        Identifier.fromNamespaceAndPath("myaddon", "kuigang"), new KuiGang());
```

注册后，这枚神煞会自动进入命盘生成（`ShenSha.of(bazi)`）、命书导出与命盘界面的神煞栏。

### 4. 挂事件钩子

`YishuEvents` 提供四个事件（服务端权威侧触发，客户端只做展示）：

```java
import com.chenchen.yishu.api.YishuEvents;

// 在「默认解读」之前插一脚：返回非 null 即接管这次解读
YishuEvents.SCHOOL_READ.register((school, worldSeed, random, subject, moment) -> {
    if (school.key().equals("qizheng") && subject.contains("彩蛋")) {
        return DivinationVerdict.of(school, "七政四余 · 彩蛋",
                java.util.List.of("§d这是一条被附属 mod 接管的解读。"), 0.9);
    }
    return null;   // 交回默认解读
});

// 神煞效果累加完之后再补一笔（跨神煞组合、按维度/年份修正等）
YishuEvents.SHENSHA_CONTRIBUTE.register((marks, acc) -> {
    if (marks.size() >= 5) {
        acc.adjustLoot(0.05);   // 五煞齐集，掉落再 +5%
    }
});

// 功德增量：给「杀灵兽」额外多扣 2 点（与内置 -6 叠加为 -8）
YishuEvents.MERIT_DELTA.register((player, entity, action) -> {
    if ("kill_spirit".equals(action)) {
        return -2;
    }
    return null;   // 不贡献
});

// 反噬表现：天雷档位落地后，额外撒一圈粒子
YishuEvents.BACKLASH_APPLY.register((level, player, backlash) -> {
    if (backlash == Divination.Backlash.THUNDER) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 0.5D, 0.5D, 0.5D, 0.1D);
    }
});
```

`MERIT_DELTA` 的 `action` 取值：`cure_zombie`（金苹果点化僵尸村民）、`feed_animal`（喂牲畜）、
`kill_villager`（杀村民/铁傀儡）、`kill_spirit`（杀灵兽）、`kill_animal`（杀牲畜）。
回调返回 `null` 表示不贡献；多个回调返回值累加。

### 5. 注册其它内容类型（宜忌 / 梦境 / 面相 / 遗迹 / 阵法 / 镇物）

除门派与神煞外，其余六类内容同样走「实现接口 + 注册进注册表」这一条路：

```java
import com.chenchen.yishu.api.*;
import com.chenchen.yishu.fate.GanZhi.WuXing;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public void registerContents() {
    // ① 黄历宜忌：一条新的「宜」事项
    Registry.register(YishuRegistries.ALMANAC,
            Identifier.fromNamespaceAndPath("myaddon", "meditate"),
            (AlmanacEntry) new AlmanacEntry() {
                @Override public String key() { return "meditate"; }
                @Override public String zh() { return "打坐吐纳"; }
                @Override public boolean favorable() { return true; }
                @Override public int magnitude() { return 6; }
            });

    // ② 梦境：一场新梦
    Registry.register(YishuRegistries.DREAM,
            Identifier.fromNamespaceAndPath("myaddon", "dream_fox"),
            (DreamEntry) new DreamEntry() {
                @Override public String sign() { return "梦见狐仙衔珠而来"; }
                @Override public String explain() { return "缘至而财随，宜交易。"; }
                @Override public boolean lucky() { return true; }
                @Override public boolean ominous() { return false; }
            });

    // ③ 面相：一种新面相
    Registry.register(YishuRegistries.FACE,
            Identifier.fromNamespaceAndPath("myaddon", "face_xian"),
            (FaceEntry) new FaceEntry() {
                @Override public String zh() { return "仙骨相"; }
                @Override public String desc() { return "神清骨秀，不染尘俗。"; }
                @Override public int luck() { return 4; }
            });

    // ④ 遗迹：一处新遗迹（下界）
    Registry.register(YishuRegistries.RUIN,
            Identifier.fromNamespaceAndPath("myaddon", "flame_altar"),
            (RuinEntry) new RuinEntry() {
                @Override public String key() { return "flame_altar"; }
                @Override public String zh() { return "烈焰祭坛"; }
                @Override public String group() { return "nether"; }
                @Override public String mechanism() { return "以火相激，火极则开"; }
                @Override public WuXing catalyst() { return WuXing.HUO; }
                @Override public String rewardZh() { return "获得烈焰核心"; }
                @Override public boolean requiresDayHexagram() { return false; }
            });

    // ⑤ 阵法：一种新阵
    Registry.register(YishuRegistries.FORMATION,
            Identifier.fromNamespaceAndPath("myaddon", "juling"),
            (FormationEntry) new FormationEntry() {
                @Override public String key() { return "juling"; }
                @Override public String zh() { return "聚灵阵"; }
                @Override public void applyTick(ServerPlayer player, ServerLevel level,
                                                BlockPos center) {
                    player.addEffect(new MobEffectInstance(
                            MobEffects.HASTE, 60 * 2, 0, true, false, true));
                }
            });

    // ⑥ 镇物：一种新镇物（需自行注册对应方块）
    Registry.register(YishuRegistries.WARD,
            Identifier.fromNamespaceAndPath("myaddon", "baojian"),
            (WardEntry) new WardEntry() {
                @Override public String key() { return "baojian"; }
                @Override public String zh() { return "宝剑"; }
                @Override public Block block() { return MyBlocks.BAO_JIAN; }
                @Override public int radius() { return 12; }
                @Override public boolean neutralizes() { return false; }
            });
}
```

注册后即与内置内容平权：宜忌进每日黄历候选池、梦境进每日梦象池、面相进相面镜、遗迹进遗迹生成、
阵法可被阵盘布下、镇物立起即自动记录并生效。**无需改任何易枢源码**。

---

## 二、资源包扩展（不用写代码）

### 1. 换贴图 / 模型 / 音效

易枢的全部贴图、模型、语言都在标准资源位置，资源包按原版规则覆盖即可：

```
<资源包>/assets/yishu/textures/...    # 贴图
<资源包>/assets/yishu/models/...      # 模型
<资源包>/assets/yishu/lang/...        # 语言
```

### 2. 改文案（本地化键）

门派与神煞的名称已经登记了翻译键，资源包覆盖 `lang/*.json` 即可改文案：

| 键格式 | 含义 | 示例 |
|---|---|---|
| `school.yishu.<key>` | 门派名 | `school.yishu.qizheng` |
| `shensha.yishu.<key>` | 神煞名 | `shensha.yishu.tianyi` |
| `almanac.yishu.<key>` | 宜忌条目名 | `almanac.yishu.dig` |
| `formation.yishu.<key>` | 阵法名 | `formation.yishu.bagua` |
| `ward.yishu.<key>` | 镇物名 | `ward.yishu.zhenzhai` |

> 附属 mod 注册的门派/神煞，接口默认 `translationKey()` 统一返回 `school.yishu.<key>` /
> `shensha.yishu.<key>`（固定 `yishu` 前缀，便于集中管理）；若要自定义前缀，可在实现类里覆写
> `translationKey()` 返回任意键，再在自己的 `lang/*.json` 里登记对应文案。

---

## 三、数据包扩展（不用写代码）

易枢的配方、掉落、标签、成就、结构、维度类型都是标准数据包 JSON，第三方数据包可直接新增或覆盖：

```
<数据包>/data/yishu/recipe/...          # 配方
<数据包>/data/yishu/loot_table/...      # 掉落表
<数据包>/data/yishu/tags/...            # 标签
<数据包>/data/yishu/advancement/...     # 成就
<数据包>/data/yishu/dimension_type/...  # 维度类型
```

---

## 四、验证清单

在易枢工程根目录：

```bash
# 编译（0 error）
./gradlew build

# 发布到本地 Maven（供附属 mod 依赖）
./gradlew publishToMavenLocal

# 运行时冒烟：看日志「易枢加载完成」且无 ERROR
./gradlew runServer
```

附属 mod 侧：`./gradlew build` 后进游戏，用 `/yishu oracle <你的门派key>` 验证新门派可被识别；
神煞则进命盘界面（B 键）查看是否出现在神煞栏。
