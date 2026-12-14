# 小志传送 · NeoForge 1.20.1

服务端模组，版本 1.0.4-neoforge。使用 Java 17 和 NeoForge 1.20.1-47.1.106。将对应 JAR 放入服务端的 `mods/`，重启后即可使用，无需客户端安装。请勿与同名 Forge 版同时安装。

- 发送请求：`/tpa Alex`。对方可在 60 秒内使用 `/tpaccept` 或 `/tpdeny`；`/tpauto` 切换自动接受。
- 家点：`/sethome home`、`/home`、`/listhome`、`/delhome home`。支持跨维度回家；删除会影响各维度同名家点。
- 返回：`/back` 使用最近一次死亡、TPA 或回家前保存的位置。

## 构建

在本目录使用 JDK 17 和 Gradle 8.10.2 运行 `gradle build`。仅发布完成 `reobfJar` 的产物。NeoForge 1.20.1 仍使用 `net.minecraftforge` 命名空间、`META-INF/mods.toml` 和 `forge` 标识，依赖坐标为 `net.neoforged:forge:1.20.1-47.1.106`。旧版 GitHub Actions 矩阵未包含本工程。
