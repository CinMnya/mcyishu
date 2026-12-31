# tools 脚本说明

这里全是开发期用的 Python 脚本，**不是模组内容**。所有资源与数据都由它们生成，改完脚本或数据源后重跑即可（脚本均幂等）。

## 生成器

| 脚本 | 产物 |
|---|---|
| `generate_assets.py` | 贴图、模型、blockstates、`items/*.json`、语言文件等 `assets/yishu/` 资源 |
| `generate_vanilla_data.py` | 配方、掉落、标签、结构、成就、村民交易等 `data/` 数据 |
| `gen_oracle_realms.py` | 七个术数界域的维度、群系、矿物、结构等独立全套内容 |
| `generate_entity_textures.py` | 灵兽贴图（从原版贴图做色相转换） |
| `generate_wiki_md.py` | 仓库里的玩家百科 `docs/yishu_wiki.md` |
| `generate_wiki.py` | 单文件百科 `docs/yishu_wiki.html`（本地预览用，已在 `.gitignore` 里，不提交） |

## 一次性数据补丁（幂等，可重跑）

| 脚本 | 内容 |
|---|---|
| `patch_round21.py` | 方块掉落补全、原矿与老三界海洋/路由 |
| `patch_round23.py` | 木板接入原版标签（工作台、箱子、床等原版配方可用） |
| `patch_round24.py` | 原木/船/台阶等进燃料与木炭相关标签 |
| `patch_round25.py` | 21 种木变体家族与运输船的配方、掉落、标签 |

## 校验（CI 会跑）

```bash
python tools/validate_worldgen.py
python tools/validate_templates.py
```

## 实机探针（需要运行中的服务端与 RCON）

`rcon_probe.py`、`rcon_realm16.py`、`rcon_tri.py` 是历史上的实机验证脚本，RCON 端口与密码从 `run/server.properties` 或环境变量读取，平常不用跑。

## 改完之后的顺序

```bash
python tools/generate_assets.py          # 改到资源时
python tools/generate_vanilla_data.py    # 改到数据时
python tools/gen_oracle_realms.py        # 改到界域维度时
python tools/generate_entity_textures.py # 改到灵兽贴图时
python tools/generate_wiki_md.py         # 改了内容要让百科跟上时

python tools/validate_worldgen.py
python tools/validate_templates.py

./gradlew build
```
