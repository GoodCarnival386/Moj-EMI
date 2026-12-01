# Moj-EMI

[简体中文](#简体中文)

An unofficial fork of [EMI](https://github.com/emilyploszaj/emi) by Emi.
GoodCarnival386 maintains the Moj-EMI modifications, including adaptive recipe
layouts, recipe text sizing, and JEI preview compatibility.

The main development line currently targets Minecraft 1.21.1 on NeoForge and
uses Mojang mappings and Java 21. The mod ID is `emi`. Replace any existing
EMI build with Moj-EMI when installing it.

## Why Moj-EMI?

The original EMI uses Yarn mappings. This fork refactors the code to use
Mojang's official mappings (Mojmap), so contributors can start adapting the
JEI integration sooner when a major JEI update changes its API. The "Moj" in
Moj-EMI comes from Mojmap.

JEI is included as a local runtime dependency from the BlameJared Maven repository:

```gradle
localRuntime "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
```

The configured JEI version is `19.76.1.484`. For JEI API types in source code,
add the matching `-common-api` and `-neoforge-api` artifacts as `compileOnly`.

Run `gradlew.bat build` to build, or `gradlew.bat runClient` to launch the client.
On Linux or macOS, use `sh ./gradlew build` or `sh ./gradlew runClient`.
The first build needs network access to download dependencies. The mod JAR is
written to `build/libs/`.

## Versions and pull requests

Ordinary builds, including builds from a fresh clone and pull requests, use a
UTC snapshot version (`yyyyMMdd-HHmmss`). For a release, run
`sh ./gradlew build -PreleaseBuild=true` (Windows: `gradlew.bat build -PreleaseBuild=true`).
This uses `mod_version` from `gradle.properties` for both the JAR name and the
version reported by NeoForge. Neither command publishes anything.

GitHub Actions runs **Build** and **Dedicated server** on pull requests and on
pushes to `main`. The server job boots a temporary NeoForge development server,
waits for readiness, sends `stop`, and checks shutdown. After the first workflow
run, select both job names as required status checks in the `main` branch ruleset
to prevent merging failing pull requests.

## License

Original EMI: copyright (c) 2022 Emi. Moj-EMI modifications: copyright (c)
2026 GoodCarnival386. Both are distributed under the [MIT License](LICENSE).
Keep the copyright notices and permission notice when redistributing the
software or substantial portions of it. The mod JAR includes `META-INF/LICENSE`.
Third-party tools and dependencies retain their own licenses.

## 简体中文

Moj-EMI 是 Emi 开发的 [EMI](https://github.com/emilyploszaj/emi) 的非官方分支。
GoodCarnival386 负责维护 Moj-EMI 的修改，包括配方布局自适应、配方文本缩放和 JEI 配方预览兼容性。

当前开发主线面向 **Minecraft 1.21.1（NeoForge）**，使用 Mojang 官方映射和 Java 21。
模组 ID 为 `emi`。安装 Moj-EMI 时，请用它替换已有的 EMI 构建。

### 为什么叫 Moj-EMI？

原版 EMI 使用 Yarn 映射。Moj-EMI 通过重构迁移到了 Mojang 官方映射（Mojmap），方便在 JEI 大版本更新改动 API 时更快着手适配。名称中的「Moj」就来自 Mojmap。

JEI 通过 BlameJared Maven 仓库作为本地运行时依赖引入。

```gradle
localRuntime "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
```

当前配置的 JEI 版本为 `19.76.1.484`。若源码需要引用 JEI API 类型，请将对应的 `-common-api` 和 `-neoforge-api` 构件声明为 `compileOnly` 依赖。

在 Windows 上，运行 `gradlew.bat build` 构建模组，或运行 `gradlew.bat runClient` 启动客户端。在 Linux 或 macOS 上，使用 `sh ./gradlew build` 或 `sh ./gradlew runClient`。首次构建需要联网下载依赖，生成的模组 JAR 位于 `build/libs/`。

### 版本与拉取请求

常规构建（包括从新克隆的仓库构建以及拉取请求中的构建）使用 UTC 时间生成快照版本号（`yyyyMMdd-HHmmss`）。构建正式版时，运行 `sh ./gradlew build -PreleaseBuild=true`（Windows 使用 `gradlew.bat build -PreleaseBuild=true`）。正式版 JAR 的文件名和 NeoForge 显示的版本号都取自 `gradle.properties` 中的 `mod_version`。这两种构建都只生成本地产物。

GitHub Actions 会在创建或更新拉取请求，以及向 `main` 推送时运行 **Build** 和 **Dedicated server** 检查。服务端检查会启动临时的 NeoForge 开发服务端，等待其就绪，发送 `stop` 命令并验证服务端正常关闭。工作流首次运行后，可在 `main` 的分支规则集中将这两项设为必需的状态检查，防止检查失败的拉取请求被合并。

### 许可证

原版 EMI 的版权归 Emi（2022 年），Moj-EMI 修改部分的版权归 GoodCarnival386（2026 年），两者均依照 [MIT 许可证](LICENSE) 分发。重新分发本软件或其实质性部分时，请保留版权声明和许可声明。模组 JAR 包含 `META-INF/LICENSE`。第三方工具和依赖适用各自的许可证。