# 参与开发

## 环境

- Minecraft **26.2**（Fabric，未混淆，官方名）
- Java **25**
- Fabric Loader 0.19.5+ / Fabric API 0.161.0+26.2
- Gradle 用仓库里的 Wrapper，不用另装

## 构建

```bash
./gradlew build
# 产物：dist/yishu-<版本>+26.2.jar
```

进游戏看效果用 `./gradlew runClient`，跑服务端冒烟用 `./gradlew runServer`（看日志出现「易枢加载完成」且无 ERROR）。

## 数据与资源

贴图、模型、语言文件、配方、掉落、标签、成就、维度、百科全部由 `tools/` 下的脚本从一份数据源生成，**不手写**。脚本分工与重建顺序见 [tools/README.md](tools/README.md)。

改了数据之后：

```bash
python tools/validate_worldgen.py
python tools/validate_templates.py
./gradlew build
```

## 约定

- 指令语法用英文，指令反馈、界面、物品与提示一律中文。
- 26.x 没有 `Identifier.of(...)`，用 `Identifier.fromNamespaceAndPath(ns, path)`。
- 26.x 没有 `mappings` 行，也没有 `remapJar`，产物就是 `jar`。
- 方块资源缺一不可：`blockstates` + `models/block` + `models/item` + `items/<id>.json` + 贴图 + `lang`。
- 提交前确认没把 `run/`、`dist/`、`build_log.txt`、RCON 密码带进来。

## 扩展接口

想写附属模组、资源包或数据包，看 [docs/ADDON.md](docs/ADDON.md)。
