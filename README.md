# Xiaozhi TPA — 多版本发布合集

一个**服务端专用**的 TPA / Home / Back 模组（`modid = xiaozhi_tpa`，显示名 **Xiaozhi TPA**），
提供 `/tpa` `/tpaccept` `/tpdeny` `/tpauto` `/sethome` `/home` `/delhome` `/listhome` `/back` 等命令。
由 Forge 1.20.1 的 `xsytpa` 移植而来，支持新旧版本服务器。

> **服务端专用**：客户端无需安装，直接在 NeoForge/Forge/Fabric 的**服务端** `mods/` 目录放入对应 jar 即可。

> 🛠️ **开发者**：工程结构、三套加载器移植要点、如何新增命令/版本，见 [`DEVELOPER.md`](DEVELOPER.md)。

## [小志传送 v1.0.4](https://github.com/xiaozhidgg/xiaozhitpa/releases/tag/v1.0.4)

Fabric 1.20.1 和 1.21.1 现已支持死亡返回。发出传送请求不再清除自己收到的请求。升级前请备份世界存档，停服并移出旧包，再安装与服务端匹配的**一个** JAR。Fabric 还需安装 Fabric API。

| Minecraft | Java | Forge | NeoForge | Fabric |
|---|---|---|---|---|
| 1.20.1 | 17 | [Forge](./forge-1.20.1/) | [NeoForge](./neoforge-1.20.1/) | [Fabric](./fabric-1.20.1/) |
| 1.21.1 | 21 | [Forge](./forge-1.21.1/) | [NeoForge](./neoforge-1.21.1/) | [Fabric](./fabric-1.21.1/) |
| 26.4 | 25 | [Forge](./forge-26.4/) | [NeoForge](./neoforge-26.4/) | [Fabric](./fabric-26.4/) |

> **NeoForge 1.20.1** 属于早期 47.1.x 分支，沿用 `net.minecraftforge` 包名和 `forge` 加载器标识。按服务端加载器选一个包即可，不要与 Forge 版同时安装。

## 命令（所有版本一致，所有玩家可用）

| 命令 | 说明 |
|---|---|
| `/tpa <玩家>` | 向玩家发送传送请求；目标开启了自动接受时立即传送。 |
| `/tpaccept [玩家\|all]` | 接受请求；不带参数接受待处理请求。 |
| `/tpdeny [玩家]` | 拒绝请求。 |
| `/tpauto` | 开关「自动接受」请求。 |
| `/sethome <名字>` | 把当前位置存为命名家点（按当前维度）。 |
| `/home [名字]` | 传送到家点（不带参数用默认 `home`），带自动补全。 |
| `/delhome <名字>` | 删除所有维度的同名家点。 |
| `/listhome` | 列出所有维度的家点。 |
| `/back` | 返回上一位置（死亡时与前一次 TPA/回家前记录）。 |

行为：TPA 请求 **60 秒超时**；每玩家**多座命名家、按维度区分**；`/back` 位置在**死亡**与**被 TPA/回家传送前**记录；数据**存档持久化**（Forge/NeoForge 存世界存档，Fabric 存世界目录 `xiaozhi_tpa_player_data.json`）。

> 💬 **提示语言**：本模组为**服务端专用**，客户端无需安装，因此命令提示是**内置中文**直接发给玩家（如「已返回家【名称】」「已tpa至 【玩家】处」），不会随客户端语言切换。OP 不会看到其他玩家的指令反馈（服务器后台日志仍正常记录）。

## 构建说明

- 1.20.1 / 1.21.1：在相应工程中使用 Gradle 8.10.2 和匹配的 Java 版本执行 `gradle build`，发布重映射后的正式包。
- 26.4：使用 Java 25 和 [构建脚本](build-26.4.py)，需按脚本说明准备对应服务端及加载器依赖。
- [GitHub Actions](.github/workflows/build.yml) 的旧构建矩阵只覆盖五个工程。完整发行版需额外构建 NeoForge 1.20.1 和三个 26.4 工程。
